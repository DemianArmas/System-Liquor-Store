# Licorería El Gato

Aplicación Java Swing con estructura MVC, Maven y formularios editables de NetBeans. El proyecto incluye splash de 4 segundos, menú principal con barra de menús, gestión de productos, inventario, proveedores, clientes, compras, ventas, caja diaria y reportes.

## Abrir en NetBeans

1. Extrae el ZIP.
2. En NetBeans usa **File > Open Project** y selecciona la carpeta `SystemLiquorStore` (la que contiene `pom.xml`).
3. Abre cada pantalla desde `Source Packages > ec.edu.espe.systemliquorstore.view`; su `.java` y `.form` quedan juntos.

## Ejecutar con MongoDB Atlas

Configura `MONGODB_URI` como variable de entorno en el proceso de NetBeans y ejecuta `ec.edu.espe.systemliquorstore.controller.ApplicationController`. La conexión usa la base `LiquorStoreDB` y no incluye el URI ni credenciales de Atlas en el ZIP.

La colección `users` valida el usuario `emayala3` y almacena salt y hash PBKDF2-HMAC-SHA256, nunca la contraseña en texto plano. La contraseña inicial sigue siendo la que ya usabas.

Las ventas se guardan en `sales` y sus líneas en `saleItems`, dentro de una transacción que también actualiza `products.stock`. El documento de venta `saleId: 1` que existe en Atlas se reconstruye con su línea vinculada por `saleId`; el siguiente identificador será 2.

Consulta `MONGODB_SETUP.md` y `LOGIN_LOCAL.md` para el esquema y configuración.

## Exportar reportes

En **Informes > Reportes y exportación**, selecciona el reporte, la carpeta y **Exportar PDF**. También puedes entrar con **Ver reportes** desde el menú principal. Los PDF se generan con los datos disponibles al momento de exportar. La carpeta predeterminada es `reports`.

- **Estado actual** — inventario y saldos de clientes.
- **Por fechas** — ventas completadas, resumen y productos más vendidos, caja diaria, órdenes a proveedores, movimientos de inventario y abonos. Ambas fechas se incluyen.
- Los botones CSV siguen disponibles para inventario, ventas y saldos.
