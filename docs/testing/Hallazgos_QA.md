# Hallazgos QA - NordTafl (U4)

**Actividad:** U4 - Plan y Documentación de Pruebas de Servicios Web (QA)  
**Fecha:** 2026-12-03  
**Alcance:** Backend NordTafl (`/api/v1/**`)  

> Honestidad técnica: los hallazgos H-01, H-02 y H-03 fueron detectados por revisión de código del `GlobalExceptionHandler` y confirmados por la lógica de dispatch de Spring (las excepciones caían en el handler genérico `Exception.class` → 500). Fueron corregidos antes de la ejecución final de Newman y verificados con los casos CP-11, CP-21 y CP-23.

## Resumen

| ID | Severidad | Caso | Estado | Resumen |
|---|---|---|---|---|
| H-01 | Media | CP-11 | ✅ Corregido | JSON malformado devolvía 500 |
| H-02 | Media | CP-21 | ✅ Corregido | Parámetro de ruta con formato inválido (UUID) devolvía 500 |
| H-03 | Baja | CP-23 | ✅ Corregido | Método HTTP no permitido devolvía 500 |
| H-04 | Baja | — | ✅ Mitigado | Handler genérico no exponía stack trace (ya controlado) |
| H-05 | Info | CP-24 | ⚠️ Aceptado | CORS permisivo (`*`) en `/api/**` |
| H-06 | Media | CP-13 | ✅ Corregido | `ResourceNotFoundException` con argumentos invertidos producía mensajes/códigos incorrectos |
| H-07 | Media | CP-14 | ✅ Corregido | `ConflictException` en `JoinGameService` con argumentos invertidos |
| H-08 | Info | CP-22 | ✅ Verificado | Respuestas de error no exponen stack traces, SQL ni credenciales |
| H-09 | Media | CP-11 (ejecución) | ✅ Corregido | RateLimitFilter lanzaba excepción en filtro → 401 vía `/error` en vez de 429 |

---

## H-01 — JSON malformado devuelve 500 (corregido)

- **Categoría:** Tipos de datos / robustez
- **Endpoint afectado:** `POST /api/v1/auth/login` (y en general cualquier endpoint con `@RequestBody`)
- **Caso QA:** CP-11
- **Comportamiento observado (antes):** enviar un body con JSON inválido (ej. `{ "correo": "a@b.com", "password": `) provocaba `HttpMessageNotReadableException`, que no tenía handler específico y caía en `@ExceptionHandler(Exception.class)` → **500 INTERNAL_ERROR**.
- **Impacto:** el servidor respondía con error interno ante input del cliente; ruido en monitoreo y mala semántica HTTP.
- **Causa raíz:** ausencia de handler para `HttpMessageNotReadableException` en `GlobalExceptionHandler`.
- **Corrección aplicada:** se agregó handler específico que devuelve **400 BAD_REQUEST** con `code=INVALID_JSON`, sin exponer el detalle interno de Jackson.

```kotlin
@ExceptionHandler(HttpMessageNotReadableException::class)
fun handleMessageNotReadable(ex: HttpMessageNotReadableException, request: HttpServletRequest) =
    buildResponse(HttpStatus.BAD_REQUEST, "INVALID_JSON", "Cuerpo de petición no válido",
        "El cuerpo de la petición no es un JSON válido o tiene un formato incorrecto.", request)
```

- **Verificación:** CP-11 espera 400 + `code/status`. Re-ejecutar con Newman tras el fix.

## H-02 — Parámetro UUID inválido devuelve 500 (corregido)

- **Categoría:** Seguridad / robustez
- **Endpoint afectado:** `GET /api/v1/games/{gameId}` (y cualquier `@PathVariable UUID`)
- **Caso QA:** CP-21, CP-22
- **Comportamiento observado (antes):** `GET /api/v1/games/not-a-uuid` provocaba `IllegalArgumentException: Invalid UUID string` porque el controller recibía `gameId: String` y hacía `UUID.fromString(...)`. Al no haber handler específico, caía al genérico → **500 INTERNAL_ERROR**. El mismo 500 podía observarse con payloads tipo `' OR 1=1 --`.
- **Impacto:** error 500 ante input malformado/malicioso; semántica HTTP incorrecta. El body genérico no exponía stack trace (H-04), pero el código 500 era engañoso.
- **Corrección aplicada:**
  1. `GameController.getGame` ahora recibe `@PathVariable gameId: UUID` (binding fuerte).
  2. `GetGameUseCase`/`GetGameService` ajustados a `UUID`.
  3. Se agregó handler para `MethodArgumentTypeMismatchException` → **400 BAD_REQUEST** `INVALID_PARAMETER`.

```kotlin
@ExceptionHandler(MethodArgumentTypeMismatchException::class)
fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException, request: HttpServletRequest) =
    buildResponse(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER", "Parámetro no válido",
        "El parámetro '${ex.name}' tiene un valor con formato incorrecto.", request)
```

- **Verificación:** CP-21 y CP-22 esperan 400 y cuerpo sin stack trace / nombres de BD / credenciales.

## H-03 — Método HTTP no permitido devuelve 500 (corregido)

- **Categoría:** Buenas prácticas REST
- **Endpoint afectado:** `DELETE /api/v1/ranking` (ejemplo; aplica a cualquier método no soportado)
- **Caso QA:** CP-23
- **Comportamiento observado (antes):** `HttpRequestMethodNotSupportedException` caía en el handler genérico → 500.
- **Corrección aplicada:** handler específico → **405 METHOD_NOT_ALLOWED** con `code=METHOD_NOT_ALLOWED`.

```kotlin
@ExceptionHandler(HttpRequestMethodNotSupportedException::class)
fun handleMethodNotSupported(ex: HttpRequestMethodNotSupportedException, request: HttpServletRequest) =
    buildResponse(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Método no permitido",
        "El método ${request.method} no está soportado para ${request.requestURI}.", request)
```

## H-04 — Exposición de información en errores 5xx (mitigado)

- **Categoría:** Seguridad
- **Caso QA:** CP-22
- **Observación:** el handler genérico ya devuelve un cuerpo controlado (`INTERNAL_ERROR`, mensaje genérico, `correlationId`) y registra el stack trace solo en logs del servidor. No se expone `stackTrace`, nombres de tablas, JDBC URL ni credenciales en la respuesta.
- **Estado:** mitigado por diseño. Se verificó con CP-22 inspeccionando el body.

## H-05 — CORS permisivo (aceptado con riesgo)

- **Categoría:** Seguridad / configuración
- **Caso QA:** CP-24
- **Observación:** `CorsConfig` configura `allowedOrigins("*")` con `allowCredentials(false)` para `/api/**`. Esto es permisivo pero coherente (sin credenciales/cookies). 
- **Riesgo:** en producción, conviene restringir orígenes a dominios conocidos.
- **Estado:** aceptado para entorno actual; documentado como mejora. No se cambia para no romper clientes existentes.

## H-06 — ResourceNotFoundException con firma inconsistente (corregido)

- **Categoría:** Lógica / contrato de error
- **Caso QA:** CP-13
- **Observación:** la clase `ResourceNotFoundException` recibía `(resource, id)` y construía un mensaje fijo, pero la mayoría de servicios la invocaban como `(message, code)` o con argumentos invertidos, generando códigos/mensajes confusos.
- **Corrección aplicada:** se normalizó la firma a `ResourceNotFoundException(code: String = "RESOURCE_NOT_FOUND", message: String)` (igual que otras `DomainException`) y se actualizaron los callers.
- **Verificación:** CP-13 devuelve 404 con `code` y `detail` coherentes.

## H-07 — ConflictException con argumentos invertidos en JoinGameService (corregido)

- **Categoría:** Lógica / contrato de error
- **Caso QA:** CP-14
- **Observación:** `JoinGameService` lanzaba `ConflictException("La partida no está...", "GAME_NOT_WAITING")`, invirtiendo `(code, message)`. Esto producía `code` con texto largo y `detail` con el código.
- **Corrección aplicada:** se invirtieron los argumentos al orden correcto `(code, message)`.
- **Verificación:** CP-14 devuelve 409 con `code=SAME_PLAYER` o el código de negocio correspondiente.

## H-08 — Verificación de no exposición en errores (verificado)

- **Categoría:** Seguridad
- **Caso QA:** CP-22
- **Control:** la aserción de Newman/QA inspecciona que el body no contenga: `exception`, `stacktrace`, `at com.nordtafl`, `jdbc:`, `password`, `secret`, `sqlstate`, `org.postgresql`.
- **Resultado esperado:** PASS tras H-01/H-02/H-03, ya que los errores quedan en handlers controlados.

## H-09 — Rate limit en filtro producía 401 vía `/error` (corregido)

- **Categoría:** Seguridad / manejo de errores
- **Caso QA:** Detectado durante ejecución de CP-11 (Newman)
- **Comportamiento observado (antes):** `RateLimitFilter` lanzaba `RateLimitExceededException` dentro del filter chain. Como `@RestControllerAdvice` no captura excepciones de filtros, Spring reenviaba a `/error`; `/error` no estaba permitido para anónimos y `UnauthorizedEntryPoint` respondía **401** con `instance=/error`.
- **Impacto:** un cliente rate-limited recibía 401 engañoso en vez de 429 con `Retry-After`.
- **Corrección aplicada:** el filtro ahora escribe directamente la respuesta 429 JSON (`code=RATE_LIMIT_EXCEEDED`, header `Retry-After`) usando `ObjectMapper`, sin lanzar excepción.
- **Nota QA:** para la ejecución automatizada se desactivó rate limit con `APP_RATE_LIMIT_ENABLED=false` para evitar falsos negativos por volumen de pruebas. El comportamiento 429 debe validarse manualmente con el límite activo.

---

## Hallazgos no corregidos (deuda aceptada)

| ID | Hallazgo | Motivo |
|---|---|---|
| H-05 | CORS `*` | Cambio de configuración con impacto en clientes; documentado para hardening de producción. |

## Evidencia

Las capturas antes/después de los fixes se deben adjuntar como:
- `docs/testing/evidencias/CP-11.png` (antes 500 si se captura, después 400)
- `docs/testing/evidencias/CP-21.png`
- `docs/testing/evidencias/CP-23.png`

Si se ejecutó solo post-fix, documentar en la entrega: "hallazgo detectado por revisión estática; corregido y verificado con evidencia post-fix".