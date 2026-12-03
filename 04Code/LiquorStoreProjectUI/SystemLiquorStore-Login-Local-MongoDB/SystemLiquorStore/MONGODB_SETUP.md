# Configuración de MongoDB Atlas

El módulo de productos utiliza la base `LiquorStoreDB` y la colección `products`.
Los documentos usan estos campos: `productCode`, `name`, `purchaseCost`,
`sellingPrice`, `stock` y `minimumStock`.

## 1. Configurar la conexión

No escribas usuario ni contraseña en el código fuente. Configura `MONGODB_URI`
como variable de entorno con el connection string nuevo de Atlas (después de
rotar la contraseña que se compartió en una captura). El URI puede terminar en
`/`; el programa selecciona `LiquorStoreDB` explícitamente.

Windows PowerShell (solo para la terminal actual):

```powershell
$env:MONGODB_URI = "mongodb+srv://<usuario>:<contraseña>@<cluster>.mongodb.net/"
mvn clean package
mvn exec:java
```

Windows CMD:

```bat
set MONGODB_URI=mongodb+srv://<usuario>:<contraseña>@<cluster>.mongodb.net/
mvn clean package
mvn exec:java
```

En NetBeans, configura la variable `MONGODB_URI` en el entorno desde el que se
inicia la aplicación. También agrega la IP pública desde la que se ejecuta el
programa en **Atlas > Network Access** y confirma que el usuario de base de datos
tenga permisos de lectura y escritura sobre `LiquorStoreDB`.

## 2. Estructura esperada

Colección: `LiquorStoreDB.products`

```json
{
  "productCode": "1",
  "name": "Cunigham",
  "purchaseCost": 5.75,
  "sellingPrice": 6.9,
  "stock": 3,
  "minimumStock": 2
}
```

El programa crea un índice único en `productCode` para evitar códigos duplicados.
Al iniciar, carga los productos desde Atlas; registrar, actualizar y eliminar
modifica la colección. Los movimientos de inventario también actualizan el stock
persistido del producto.
