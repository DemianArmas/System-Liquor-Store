# Acceso de la aplicación

El inicio de sesión consulta `LiquorStoreDB.users` en MongoDB Atlas. Si falta la cuenta inicial, la aplicación la crea con contraseña derivada mediante PBKDF2-HMAC-SHA256, salt e iteraciones. No se guarda la contraseña en texto plano.

- Usuario: `emayala3`
- Contraseña inicial: `mateo23112007`

Configura la conexión de Atlas por separado con `MONGODB_URI`. En el primer inicio se crea un índice único para `users.username`.
