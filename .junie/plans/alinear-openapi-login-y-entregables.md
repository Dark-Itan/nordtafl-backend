---
sessionId: session-261201-223602-tm45
---

# Requisitos

### Objetivo
- Hacer que Swagger/OpenAPI describa el login como público, tal como ya está configurado, y generar los archivos de entrega desde el contrato real de la aplicación.
- Mantener intactos la ruta `POST /api/v1/auth/login`, su petición/respuesta y la lógica de autenticación.

### Alcance
- Cambio quirúrgico en la anotación OpenAPI de `LoginController`.
- Al final, exportar `docs/openapi.yaml`, una colección Postman y entornos Postman de desarrollo/producción basados en la especificación generada y los servidores configurados.
- No modificar `run.ps1`, `SecurityConfig`, casos de uso, filtros, DTOs, dominio ni `application.properties`.

### Límites y honestidad de entrega
- Hoy solo existe `application.properties`, activa el perfil `dev` y no hay `application-dev.yml` ni `application-prod.yml`. El plan no inventará esos perfiles ni afirmará que los entornos Postman los sustituyen; por tanto, ese requisito literal de la práctica seguirá pendiente si exige archivos YAML de Spring.
- Los entornos Postman usarán las URLs declaradas en `OpenApiConfig` como valores configurados, no como prueba de que producción esté disponible; no incluirán secretos ni tokens reales.
- `application.properties` contiene valores de respaldo para credenciales/secretos. No se modificarán en este alcance porque podría afectar el arranque; la conformidad total con la regla de secretos de `AGENTS.md` requiere una tarea separada y una migración verificada.

# Diseño técnico

### Implementación actual
- `LoginController.kt` anota `POST /api/v1/auth/login` con `SecurityRequirement(name = "bearerAuth")`, aunque `SecurityConfig.kt` marca esa ruta como `permitAll()`.
- `OpenApiConfig.kt` registra el esquema Bearer JWT, pero no aplica seguridad global; las operaciones protegidas declaran su requisito individualmente.
- `build.gradle.kts` ya incluye Springdoc 2.6.0. `run.ps1` carga el `.env` y ejecuta `gradlew.bat bootRun`; se mantendrá sin cambios.
- No existen todavía `docs/openapi.yaml` ni archivos de colección/entorno Postman.

### Decisión y cambios propuestos
- En `LoginController.kt`, retirar únicamente `security = [SecurityRequirement(name = "bearerAuth")]` de `@Operation` y el import que quede sin uso. No modificar la configuración de seguridad real ni el esquema Bearer usado por los endpoints protegidos.
- Iniciar la aplicación solo mediante el `run.ps1` existente y, si el entorno configurado lo permite, tomar `/v3/api-docs.yaml` como fuente de `docs/openapi.yaml`; generar la colección Postman a partir de esa especificación, evitando reconstruir contratos a mano.
- Crear los entornos Postman usando únicamente URLs ya declaradas en `OpenApiConfig` y variables vacías para tokens. No agregar perfiles Spring YAML ni alterar valores de configuración en esta tarea.

### Validación
- Compilar y ejecutar las pruebas existentes sin modificar casos de uso ni lógica de negocio.
- Revisar la especificación servida: login sin requisito de Bearer y operaciones protegidas aún documentadas con `bearerAuth`.
- Validar que YAML y JSON exportados sean parseables y correspondan a las rutas/esquemas generados. Si faltan servicios o variables para arrancar, informar el bloqueo y no fabricar artefactos como si fueran una exportación real.

# Delivery Steps

### ✓ Step 1: Alinear la seguridad OpenAPI del login
Swagger deja de exigir un Bearer JWT para el login, sin cambiar el comportamiento del backend.
- En `src/main/kotlin/com/nordtafl/features/auth/infrastructure/adapter/in/rest/LoginController.kt`, retirar el requisito `bearerAuth` de `@Operation` y eliminar su import si queda sin uso.
- Mantener `SecurityConfig.kt`, la ruta, las respuestas HTTP y la delegación a `LoginUseCase` sin cambios.
- Compilar y ejecutar las pruebas existentes; comprobar que el endpoint mantiene su contrato.

### ! Step 2: Comprobar el contrato publicado con el arranque existente
La especificación generada refleja login público y conserva los requisitos de autenticación de las operaciones protegidas.
- Arrancar con el `run.ps1` existente y el `.env` que ya usa el usuario, sin editar el script ni añadir valores ficticios.
- Consultar `/v3/api-docs` o `/v3/api-docs.yaml` y verificar la seguridad de login y de al menos una operación protegida.
- Si faltan servicios o variables para iniciar la aplicación, registrar el impedimento y no simular una especificación exportada.

### ! Step 3: Generar y validar las entregas
Los archivos OpenAPI y Postman se exportan desde el contrato real, con URLs configuradas y sin credenciales reales.
- Guardar la especificación servida en `docs/openapi.yaml`.
- Crear la colección Postman JSON basada en la especificación y entornos Postman dev/prod con las URLs que constan en `OpenApiConfig` y variables de token vacías.
- Validar sintaxis y correspondencia de rutas/esquemas; dejar explícito que no se crearon `application-dev.yml` ni `application-prod.yml`, que no existen hoy y quedan fuera de este alcance para no cambiar el arranque.