package ec.edu.espe.systemliquorstore.persistence;

import com.google.gson.FieldNamingStrategy;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ec.edu.espe.systemliquorstore.model.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

final class JsonFieldNames implements FieldNamingStrategy {
    private final Map<Class<?>, Map<String, String>> names = new HashMap<>();

    JsonFieldNames() {
        names.put(CashExpense.class, Map.ofEntries(
                Map.entry("description", "descripcion"),
                Map.entry("amount", "monto")));
        names.put(Customer.class, Map.ofEntries(
                Map.entry("customerId", "idCliente"),
                Map.entry("name", "nombre"),
                Map.entry("nationalId", "cedula")));
        names.put(CustomerPayment.class, Map.ofEntries(
                Map.entry("paymentId", "idPago"),
                Map.entry("customerId", "idCliente"),
                Map.entry("date", "fecha"),
                Map.entry("amount", "monto")));
        names.put(DailyCashRecord.class, Map.ofEntries(
                Map.entry("date", "fecha"),
                Map.entry("openingCash", "efectivoInicial"),
                Map.entry("countedCash", "efectivoContado"),
                Map.entry("cashCountRecorded", "conteoRegistrado"),
                Map.entry("expenses", "gastos")));
        names.put(Product.class, Map.ofEntries(
                Map.entry("productCode", "codigoProducto"),
                Map.entry("name", "nombre"),
                Map.entry("purchaseCost", "costoCompra"),
                Map.entry("sellingPrice", "precioVenta"),
                Map.entry("stock", "existencias"),
                Map.entry("minimumStock", "existenciasMinimas")));
        names.put(PurchaseOrder.class, Map.ofEntries(
                Map.entry("orderId", "idPedido"),
                Map.entry("supplierId", "idProveedor"),
                Map.entry("orderDate", "fechaPedido"),
                Map.entry("status", "estado"),
                Map.entry("receivedDate", "fechaRecepcion"),
                Map.entry("items", "detalles")));
        names.put(PurchaseOrderItem.class, Map.ofEntries(
                Map.entry("productCode", "codigoProducto"),
                Map.entry("quantity", "cantidad")));
        names.put(Sale.class, Map.ofEntries(
                Map.entry("saleId", "idVenta"),
                Map.entry("date", "fecha"),
                Map.entry("seller", "vendedor"),
                Map.entry("paymentType", "tipoPago"),
                Map.entry("customerId", "idCliente"),
                Map.entry("items", "detalles"),
                Map.entry("subtotal", "subtotal"),
                Map.entry("discountPercentage", "porcentajeDescuento"),
                Map.entry("discountAmount", "valorDescuento"),
                Map.entry("totalAmount", "total"),
                Map.entry("ageVerified", "edadVerificada"),
                Map.entry("completed", "completada")));
        names.put(SaleItem.class, Map.ofEntries(
                Map.entry("productCode", "codigoProducto"),
                Map.entry("productName", "nombreProducto"),
                Map.entry("quantity", "cantidad"),
                Map.entry("unitPurchaseCost", "costoUnitario"),
                Map.entry("unitSellingPrice", "precioUnitario")));
        names.put(StockMovement.class, Map.ofEntries(
                Map.entry("movementId", "idMovimiento"),
                Map.entry("date", "fecha"),
                Map.entry("productCode", "codigoProducto"),
                Map.entry("movementType", "tipoMovimiento"),
                Map.entry("quantity", "cantidad")));
        names.put(StoreData.class, Map.ofEntries(
                Map.entry("products", "productos"),
                Map.entry("movements", "movimientos"),
                Map.entry("suppliers", "proveedores"),
                Map.entry("orders", "pedidos"),
                Map.entry("sales", "ventas"),
                Map.entry("customers", "clientes"),
                Map.entry("payments", "pagos"),
                Map.entry("cashRecords", "cajas")));
        names.put(Supplier.class, Map.ofEntries(
                Map.entry("supplierId", "idProveedor"),
                Map.entry("name", "nombre"),
                Map.entry("contact", "contacto")));
    }

    @Override
    public String translateName(Field field) {
        return names.getOrDefault(field.getDeclaringClass(), Map.of()).getOrDefault(field.getName(), field.getName());
    }

    void normalizeSales(JsonObject root) {
        for (JsonElement element : root.getAsJsonArray("ventas")) {
            JsonObject sale = element.getAsJsonObject();
            rename(sale, "saleDate", "fecha");
            rename(sale, "saleItems", "detalles");
            names.get(Sale.class).forEach((key, value) -> rename(sale, key, value));
            if (sale.has("detalles")) {
                for (JsonElement item : sale.getAsJsonArray("detalles")) {
                    names.get(SaleItem.class).forEach((key, value) -> rename(item.getAsJsonObject(), key, value));
                }
            }
        }
    }

    private void rename(JsonObject object, String key, String value) {
        if (object.has(key) && !object.has(value)) {
            object.add(value, object.remove(key));
        }
    }
}
