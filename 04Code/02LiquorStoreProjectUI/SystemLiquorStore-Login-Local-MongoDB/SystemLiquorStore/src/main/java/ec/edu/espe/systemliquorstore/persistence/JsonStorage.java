package ec.edu.espe.systemliquorstore.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class JsonStorage {
    private final Path directory;
    private final Gson gson;
    private final JsonFieldNames fieldNames = new JsonFieldNames();
    private static final String[] FILE_NAMES = {
        "products.json", "stock_movements.json", "suppliers.json", "purchase_orders.json",
        "sales.json", "customers.json", "customer_payments.json", "cash_records.json"
    };
    private static final String[] LIST_NAMES = {
        "productos", "movimientos", "proveedores", "pedidos", "ventas", "clientes", "pagos", "cajas"
    };

    public JsonStorage(String directory) {
        this.directory = Paths.get(directory).toAbsolutePath().normalize();
        JsonSerializer<LocalDate> writer = (date, type, context) -> new JsonPrimitive(date.toString());
        JsonDeserializer<LocalDate> reader = (json, type, context) -> LocalDate.parse(json.getAsString());
        gson = new GsonBuilder()
                .setFieldNamingStrategy(fieldNames)
                .registerTypeAdapter(LocalDate.class, writer)
                .registerTypeAdapter(LocalDate.class, reader)
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
    }

    public boolean exists() {
        for (String name : FILE_NAMES) {
            if (Files.exists(directory.resolve(name))) {
                return true;
            }
        }
        return false;
    }

    public String getFilePath() {
        return directory.toString();
    }

    public StoreData load() throws IOException {
        JsonObject root = new JsonObject();
        try {
            for (int i = 0; i < FILE_NAMES.length; i++) {
                String json = Files.readString(directory.resolve(FILE_NAMES[i]), StandardCharsets.UTF_8);
                JsonElement list = JsonParser.parseString(json);
                if (!list.isJsonArray()) {
                    throw new IOException("Expected a list in " + FILE_NAMES[i] + ".");
                }
                root.add(LIST_NAMES[i], list);
            }
            fieldNames.normalizeSales(root);
            translateValues(root, false);
            StoreData data = gson.fromJson(root, StoreData.class);
            validateData(data);
            return data;
        } catch (IOException exception) {
            throw new IOException("Could not read JSON files: " + exception.getMessage(), exception);
        } catch (RuntimeException exception) {
            throw new IOException("Invalid JSON data or format.", exception);
        }
    }

    public void save(StoreData data) throws IOException {
        validateData(data);
        JsonObject root = gson.toJsonTree(data).getAsJsonObject();
        translateValues(root, true);
        Path[] temporaryFiles = new Path[FILE_NAMES.length];
        String[] previousContents = new String[FILE_NAMES.length];
        int replaced = 0;
        try {
            Files.createDirectories(directory);
            for (int i = 0; i < FILE_NAMES.length; i++) {
                Path file = directory.resolve(FILE_NAMES[i]);
                if (Files.exists(file)) {
                    previousContents[i] = Files.readString(file, StandardCharsets.UTF_8);
                }
                temporaryFiles[i] = Files.createTempFile(directory, "store-", ".tmp");
                Files.writeString(temporaryFiles[i], gson.toJson(root.get(LIST_NAMES[i])) + "\n",
                        StandardCharsets.UTF_8);
            }
            for (int i = 0; i < FILE_NAMES.length; i++) {
                Files.move(temporaryFiles[i], directory.resolve(FILE_NAMES[i]), StandardCopyOption.REPLACE_EXISTING);
                replaced++;
            }
        } catch (IOException exception) {
            for (int i = 0; i < replaced; i++) {
                try {
                    Path file = directory.resolve(FILE_NAMES[i]);
                    if (previousContents[i] == null) {
                        Files.deleteIfExists(file);
                    } else {
                        Files.writeString(file, previousContents[i], StandardCharsets.UTF_8);
                    }
                } catch (IOException restoreException) {
                    exception.addSuppressed(restoreException);
                }
            }
            throw new IOException("Could not write JSON files. Check the data directory.", exception);
        } finally {
            for (Path file : temporaryFiles) {
                if (file != null) {
                    try {
                        Files.deleteIfExists(file);
                    } catch (IOException exception) {
                    }
                }
            }
        }
    }

    public StoreData copy(StoreData data) throws IOException {
        validateData(data);
        return gson.fromJson(gson.toJson(data), StoreData.class);
    }

    private void validateData(StoreData data) throws IOException {
        if (data == null) {
            throw new IOException("No data to save.");
        }
        String error = data.getValidationError();
        if (!error.isEmpty()) {
            throw new IOException(error);
        }
    }

    private void translateValues(JsonElement element, boolean toSpanish) {
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                translateValues(item, toSpanish);
            }
        } else if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("fechaPedido")) {
                if (toSpanish && !object.has("fechaRecepcion")) {
                    object.addProperty("fechaRecepcion", "");
                } else if (!toSpanish && new JsonPrimitive("").equals(object.get("fechaRecepcion"))) {
                    object.remove("fechaRecepcion");
                }
            }
            String[] fields = {"tipoMovimiento", "estado", "vendedor", "tipoPago"};
            String[] english = {"ENTRY", "EXIT", "PENDING", "RECEIVED", "OWNER", "EMPLOYEE", "CASH", "CREDIT"};
            String[] spanish = {"ENTRADA", "SALIDA", "PENDIENTE", "RECIBIDO", "PROPIETARIO", "EMPLEADO", "CONTADO", "CREDITO"};
            for (String field : fields) {
                if (object.has(field) && object.get(field).isJsonPrimitive()) {
                    String value = object.get(field).getAsString();
                    for (int i = 0; i < english.length; i++) {
                        if (value.equals(toSpanish ? english[i] : spanish[i])) {
                            object.addProperty(field, toSpanish ? spanish[i] : english[i]);
                            break;
                        }
                    }
                }
            }
            for (JsonElement value : object.asMap().values()) {
                translateValues(value, toSpanish);
            }
        }
    }
}