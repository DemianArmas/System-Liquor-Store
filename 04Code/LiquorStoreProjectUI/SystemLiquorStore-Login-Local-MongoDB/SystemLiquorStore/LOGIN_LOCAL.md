# Acceso local de la aplicación

El inicio de sesión se valida localmente en Java y no consulta MongoDB ni crea una colección de usuarios.

- Usuario: `emayala3`
- Contraseña inicial: `mateo23112007`

La contraseña no se almacena en texto plano: `LocalAuthenticator` compara un hash PBKDF2-HMAC-SHA256 con salt e iteraciones fijas.

Este acceso local es independiente de las credenciales de MongoDB. La conexión a MongoDB sigue siendo necesaria para las funciones que utilizan la base de datos.
