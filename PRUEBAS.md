# Comprobaciones reales pendientes de ejecutar
Base nueva de desarrollo. Ejecutar backend y comprobar en navegador. Si hay errores de arranque, leer la primera causa y comprobar `docker ps`, puerto 3309, clave local y Maven.

## Postman
Usar base http://localhost:8082. Body raw JSON y Content-Type application/json. Registrar cuatro cuentas con nombre,email,password (ej. Prueba123) y preparar Admin con SQL del README. Obtener tokens en POST /auth/login con email,password. Authorization → Bearer Token. Guardar tokens localmente, no publicarlos.

1. GET /incidencias sin token → 401. Con token basura → 401.
2. POST /incidencias con Ana → 201, guardar id. Body {"titulo":"Proyector","descripcion":"No enciende","autorId":999,"estado":"RESUELTA"}. El DTO no usa autorId ni estado: debe quedar Ana y ABIERTA (si el servidor rechaza campos adicionales, repetir sin ellos).
3. Crear otra incidencia con Luis. GET /incidencias como Ana debe contener solo sus incidencias. GET /incidencias/ID_LUIS como Ana → 403; GET propia → 200.
4. Con token Ana, PATCH /incidencias/ID_Ana/estado {"estado":"RESUELTA"} → 403; DELETE → 403; GET /usuarios → 403; PATCH /usuarios/ID/rol {"rol":"ROLE_ADMIN"} → 403.
5. Admin asigna técnico por PATCH /usuarios/ID/rol. Rol ROLE_INVENTADO → 400. Técnico inicia sesión de nuevo. GET /incidencias → ambas; PATCH /incidencias/ID/estado → 200; DELETE → 403.
6. Admin GET /usuarios → 200, nunca devuelve password; DELETE /incidencias/ID → 204. GET id borrado → 404.
7. Guardar token válido de Ana, reiniciar aplicación sin modificar clave, repetir GET → 200. Cambiar su rol con Admin; token antiguo conserva rol anterior, token nuevo refleja cambio. Restaurar rol tras ensayo.
8. Expiración: para probar en una base de pruebas, arranca con `--jwt.expiration-ms=1000`, obtén token y espera más de 61 segundos (validador puede tolerar 60 segundos de desfase), comprueba 401. Restablecer 86400000.
9. Navegador: registro, inicio/cierre, crear, listar, actualizar estado como técnico y eliminar/cambiar rol como Admin. Comprobar mensajes de errores.

## Script opcional
`python pruebas.py` / `py pruebas.py` crea cuatro usuarios de prueba con sufijo aleatorio, te pide promover el administrador mediante SQL y verifica los códigos y propiedad. Requiere servidor activo y acceso SQL. No borra cuentas de prueba; usar una BD de laboratorio. Los resultados no se han ejecutado en el entorno de generación.
