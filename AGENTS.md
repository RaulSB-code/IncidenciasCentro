# Instrucciones para agentes de IA
- Java 21, Spring Boot 4 (misma versión que MatriculasSpring del aula), Maven, MySQL, Lombok, Jakarta Validation, Spring Security, JJWT y OAuth2 Resource Server. Frontend HTML/CSS/JS sin frameworks.
- Mantener paquetes entity, repository, dto, service, controller, config y exception. Usar nombres sencillos y código explicable. Preferir patrones de los apuntes del profesor (UserDetails, Authentication, @PreAuthorize, records, JpaRepository).
- No aceptar autor, rol privilegiado, contraseña codificada ni estado inicial desde un registro/creación público. Validar DTO con @Valid. No devolver entidades Usuario ni hashes. Comprobar propietario en listados y acceso por id.
- No introducir dependencias ni abstracciones adicionales sin explicar por qué. Documentar cambios, pruebas reales y limitaciones. No inventar resultados ni prompts. No subir claves ni datos privados. Hacer commits reales después de revisar los cambios.
