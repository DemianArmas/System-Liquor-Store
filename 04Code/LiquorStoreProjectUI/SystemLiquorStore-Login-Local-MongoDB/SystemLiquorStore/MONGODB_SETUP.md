# Configuración de MongoDB Atlas

## Conexión

Define `MONGODB_URI` en el entorno con el que inicias NetBeans. No pegues el URI en el código ni lo incluyas en el ZIP. La aplicación selecciona la base `LiquorStoreDB`; agrega la IP de tu equipo en **Atlas > Network Access** y asigna a tu usuario de base de datos permisos de lectura y escritura.

PowerShell (terminal actual):

```powershell
$env:MONGODB_URI = "mongodb+srv://<usuario>:<contraseña>@<cluster>.mongodb.net/"
mvn clean package
mvn exec:java
```

## Productos

La colección `products` conserva `productCode`, `name`, `purchaseCost`, `sellingPrice`, `stock` y `minimumStock`. El índice único impide repetir códigos.

## Ventas

La aplicación usa el esquema que ya existe en Atlas:

- `sales` contiene la cabecera: `saleId`, `date`, `seller`, `paymentType`, `customerId`, `subtotal`, `discountPercentage`, `discountAmount`, `totalAmount`, `ageVerified` y `completed`.
- `saleItems` contiene cada producto de la venta: `saleId`, `productCode`, `productName`, `quantity`, `unitPurchaseCost` y `unitSellingPrice`.

La relación entre ambas colecciones se hace por `saleId`. Al guardar una venta, se insertan la cabecera y sus detalles y se actualiza `products.stock` dentro de una transacción. Atlas soporta transacciones. Una instancia local debe ejecutarse como replica set.

Los documentos históricos pueden usar los nombres en español (`idVenta`, `fecha`, `detalles`, etc.) y guardar los productos dentro de `detalles`, o guardar sus líneas en `saleItems`. La aplicación lee ambos formatos sin migrar ni modificar las ventas existentes. Las ventas nuevas se guardan con una cabecera en inglés y sus líneas en `saleItems`; el siguiente identificador se calcula tomando en cuenta `saleId` e `idVenta`.

## Usuarios

El inicio de sesión usa `LiquorStoreDB.users`. Guarda `username`, `passwordAlgorithm`, `passwordSalt`, `passwordHash` e `iterations`. La contraseña se valida mediante PBKDF2-HMAC-SHA256 y nunca se almacena en texto plano. Si falta `emayala3`, el programa crea la cuenta inicial con su hash y agrega el índice único `uq_user_username`.
