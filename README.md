# IncidenciasCentro

API REST para registrar y gestionar incidencias de un centro educativo utilizando Spring Boot, MySQL y JWT.

La aplicación dispone de tres roles:

- USER: crear y consultar sus propias incidencias.
- TECNICO: consultar todas las incidencias y modificar su estado.
- ADMIN: también puede eliminar incidencias y gestionar usuarios.

## Instalación y ejecución

Requisitos: Java 21, Maven, MySQL e IntelliJ.

Crear la base de datos mediante Docker:

```bash
docker run -d --name mysql_incidencias -p 127.0.0.1:3309:3306 -e MYSQL_ROOT_PASSWORD=1234 -e MYSQL_DATABASE=incidencias mysql:8.0
```

Si el contenedor ya existe:

```bash
docker start mysql_incidencias
```

Generar la clave JWT una sola vez.

Windows:

```powershell
powershell -ExecutionPolicy Bypass -File preparar-clave.ps1
```

Linux:

```bash
sh preparar-clave.sh
```

La clave se guarda localmente y no se sube a GitHub.

Abrir el proyecto en IntelliJ y ejecutar IncidenciasCentroApplication.

Frontend: http://localhost:8082/frontend/index.html

## Endpoints

| Método | Ruta | Permisos |
|---|---|---|
| POST | /auth/register | Público |
| POST | /auth/login | Público |
| GET | /incidencias | Según rol |
| GET | /incidencias/{id} | Según rol |
| POST | /incidencias | Todos |
| PATCH | /incidencias/{id}/estado | TECNICO y ADMIN |
| DELETE | /incidencias/{id} | ADMIN |
| GET | /usuarios | ADMIN |
| PATCH | /usuarios/{id}/rol | ADMIN |

Las peticiones protegidas deben incluir Authorization: Bearer TOKEN.

## Seguridad

Las contraseñas se almacenan mediante BCrypt y todos los usuarios se registran inicialmente con ROLE_USER.

Se utiliza SecurityConfig y @PreAuthorize para controlar el acceso a los endpoints.

El autor de cada incidencia se obtiene mediante Authentication. También se comprueba que un usuario básico no pueda consultar incidencias ajenas modificando la URL.

El código 401 indica que el usuario no está autenticado correctamente y el 403 que no dispone de los permisos necesarios.

## Cambio de roles

Si se modifica el rol de un usuario, su JWT anterior conserva los permisos hasta que caduque.

Algunas soluciones serían:

- Consultar el rol en la base de datos en cada petición: cambio inmediato, pero aumenta las consultas.
- Revocar tokens y renovarlos: requiere almacenar información adicional.
- Reducir la duración del token: más sencillo, pero el cambio no es inmediato.

Para esta aplicación elegiría la primera opción por su sencillez y porque no se espera una gran cantidad de usuarios.

## Uso de IA

He utilizado ChatGPT (chat de IA) como ayuda para desarrollar el código, resolver dudas y generar el frontend.

También he utilizado como referencia el proyecto MatriculasSpring y los apuntes.

Las indicaciones sobre las tecnologías del proyecto se encuentran en AGENTS.md.

## Decisiones tomadas

- Utilizar los puertos 3309 y 8082 para evitar conflictos con otros proyectos.
- Mantener la misma clave JWT al reiniciar la aplicación.
- Utilizar DTO para no exponer contraseñas.
- Utilizar un enum para los estados de las incidencias.
- Separar la lógica de negocio en servicios.

## Comprobaciones

El archivo PRUEBAS.md recoge las comprobaciones de autenticación, permisos, acceso a incidencias propias y funcionamiento de los diferentes roles.

Para preparar el primer administrador se modifica su rol directamente en la base de datos:

```sql
UPDATE usuarios SET rol='ROLE_ADMIN'
WHERE email='admin@ejemplo.test';
```

Los demás roles pueden gestionarse desde el frontend utilizando la cuenta de administrador.
