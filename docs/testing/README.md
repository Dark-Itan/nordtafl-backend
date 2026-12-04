# QA Testing - NordTafl (U4)

Documentación y ejecución de pruebas de servicios web para la actividad **U4 - Plan y Documentación de Pruebas de Servicios Web (QA)**.

## Estructura

```
docs/testing/
├── casos/
│   └── qa-cases.json              # Fuente de verdad: 24 casos CP-01..CP-24
├── scripts/
│   ├── build-collection.js        # Genera colección Postman desde qa-cases.json
│   ├── generar-matriz.js          # Convierte resultados Newman a Matriz_Pruebas_QA.md
│   └── run-qa.ps1                 # Automatiza: reset docker, seed, fixtures, newman, matriz
├── evidencias/
│   └── .gitkeep                   # Colocar aquí CP-01.png ... CP-24.png
├── reporte/
│   └── (generado por ejecución)   # newman-results.json, qa-env.json
├── NordTafl_QA_Collection.json    # Generado por build-collection.js
├── Matriz_Pruebas_QA.md           # Matriz con esperado/obtenido/estado/evidencia
├── Hallazgos_QA.md                # Hallazgos H-01..H-08
└── README.md
```

## 1) Levantar entorno limpio

> Requiere Docker Desktop, Node.js, npm, y Newman (`npm i -g newman`).
> Para evitar falsos negativos por rate limit durante la suite automatizada, ejecuta con `APP_RATE_LIMIT_ENABLED=false` (ver abajo).

Desde la raíz del repo:

```powershell
# 1. Limpiar volúmenes y levantar stack (DB limpia, rate limit desactivado para QA)
$env:APP_RATE_LIMIT_ENABLED="false"
docker compose down -v
docker compose up -d --build

# 2. Esperar a que el backend responda
#    http://localhost:8080/ debe devolver 200
```

El script automatizado hace todo (reset + seed + fixtures + Newman + matriz):

```powershell
powershell -ExecutionPolicy Bypass -File docs/testing/scripts/run-qa.ps1
```

Opciones útiles:
- `-SkipDockerReset` — no hace `down -v/up`, usa el stack ya levantado.
- `-SkipBuild` — no reconstruye la imagen (solo si no cambiaste código).

## 2) Datos de prueba (sembrados por el script)

| Usuario | Email | Password | Rol/Estado | Uso |
|---|---|---|---|---|
| user1 | `qa1@nordtafl.test` | `Password123!` | JUGADOR / ACTIVO / verificado | dueño de partidas, casos principales |
| user2 | `qa2@nordtafl.test` | `Password123!` | JUGADOR / ACTIVO / verificado | atacante / movimiento fuera de turno |
| user3 | `qa3@nordtafl.test` | `Password123!` | JUGADOR / ACTIVO / verificado | acceso 403 a partida ajena |
| user4 | `qa4@nordtafl.test` | `Password123!` | JUGADOR / ACTIVO / verificado | eliminación de cuenta (CP-06) |
| user5 (seed) | `qadup.qa@gmail.com` | `Password123!` | JUGADOR / ACTIVO / verificado | soporte CP-12 (duplicado con dominio válido MX) |

Fixtures creados por el script:
- `game_id`: partida creada por user1, estado ESPERANDO.
- `game_started_id`: partida creada por user1, user2 unido, estado EN_CURSO, turno defensor.
- `confirmation_token`: obtenido verificando OTP `123456` con propósito `ELIMINAR_CUENTA` para user4.

## 3) Evidencias (capturas)

Las 24 capturas están en `docs/testing/evidencias/CP-01.png` ... `CP-24.png`.

**Vista accesible para el profesor (sin descargar):**  
https://raw.githack.com/Dark-Itan/nordtafl-backend/main/docs/testing/evidencias/index.html

También puedes abrir localmente `docs/testing/evidencias/index.html`.

## 4) Cómo tomar capturas en Postman (manual alternativo)

1. Importa `docs/testing/NordTafl_QA_Collection.json` (o crea las requests manualmente con la tabla de abajo).
2. Crea un Environment con: `baseUrl=http://localhost:8080`, `token_user1`, `token_user2`, `token_user3`, `token_user4`, `refresh_user1`, `confirmation_token`, `game_id`, `game_started_id`.
3. Ejecuta en orden los casos que tienen dependencias (CP-01/02 antes de los que usan tokens/ids, CP-06 al final porque elimina user4).
4. En cada captura debe verse: **método + URL**, **headers/body enviados**, **status code HTTP**, y **body JSON de respuesta**.
5. Guarda como `docs/testing/evidencias/CP-01.png`, ..., `CP-24.png`.

## 5) Lista de 24 casos (para Postman)

> `{{baseUrl}}` = `http://localhost:8080`. Reemplaza variables `{{...}}` por valores reales obtenidos durante la ejecución.

| ID | Cat. | Método | URL exacta | Headers | Body (JSON) | Esperado |
|---|---|---|---|---|---|---:|
| CP-01 | Funcional | POST | `{{baseUrl}}/api/v1/games` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{ "tableroTamano": 11 }` | 201 |
| CP-02 | Funcional | POST | `{{baseUrl}}/api/v1/auth/login` | `Content-Type: application/json` | `{ "correo": "qa1@nordtafl.test", "password": "Password123!" }` | 200 |
| CP-03 | Funcional | GET | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 200 |
| CP-04 | Funcional | PUT | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{ "nombre": "Nombre Actualizado" }` | 200 |
| CP-05 | Funcional | GET | `{{baseUrl}}/api/v1/games/{{game_id}}` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 200 |
| CP-06 | Funcional | DELETE | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user4}}`, `X-Confirmation-Token: {{confirmation_token}}` | _(sin body)_ | 204 |
| CP-07 | Tipos/Esquema | POST | `{{baseUrl}}/api/v1/auth/register` | `Content-Type: application/json` | `{ "nombre": "Test QA", "correo": "no-es-correo", "password": "Password123!", "aceptoTerminos": true }` | 400 |
| CP-08 | Tipos/Esquema | POST | `{{baseUrl}}/api/v1/auth/register` | `Content-Type: application/json` | `{ "nombre": "Test QA", "correo": "qa-short@nordtafl.test", "password": "Ab1!", "aceptoTerminos": true }` | 400 |
| CP-09 | Tipos/Esquema | POST | `{{baseUrl}}/api/v1/games` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{ "tableroTamano": 15 }` | 400 |
| CP-10 | Tipos/Esquema | PUT | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{ "nombre": "Nombre123" }` | 400 |
| CP-11 | Tipos/Esquema | POST | `{{baseUrl}}/api/v1/auth/login` | `Content-Type: application/json` | `{ "correo": "qa1@nordtafl.test", "password": ` _(JSON malformado, sin cerrar)_ | 400 |
| CP-12 | Lógica/Negocio | POST | `{{baseUrl}}/api/v1/auth/register` | `Content-Type: application/json` | `{ "nombre": "Duplicado QA", "correo": "qadup.qa@gmail.com", "password": "Password123!", "aceptoTerminos": true }` | 409 |
| CP-13 | Lógica/Negocio | GET | `{{baseUrl}}/api/v1/games/00000000-0000-0000-0000-000000000099` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 404 |
| CP-14 | Lógica/Negocio | POST | `{{baseUrl}}/api/v1/games/{{waiting_game_id}}/join` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{}` | 409 |
| CP-15 | Lógica/Negocio | POST | `{{baseUrl}}/api/v1/games/{{game_started_id}}/move` | `Authorization: Bearer {{token_user2}}`, `Content-Type: application/json` | `{ "origen": "A1", "destino": "A2" }` | 409 |
| CP-16 | Seguridad | GET | `{{baseUrl}}/api/v1/users/me` | _(sin Authorization)_ | _(sin body)_ | 401 |
| CP-17 | Seguridad | GET | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user1}}tampered` | _(sin body)_ | 401 |
| CP-18 | Seguridad | GET | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{refresh_user1}}` | _(sin body)_ | 401 |
| CP-19 | Seguridad | GET | `{{baseUrl}}/api/v1/games/{{game_id}}` | `Authorization: Bearer {{token_user3}}` | _(sin body)_ | 403 |
| CP-20 | Seguridad | PUT | `{{baseUrl}}/api/v1/users/me` | `Authorization: Bearer {{token_user1}}`, `Content-Type: application/json` | `{ "nombre": "<script>alert(1)</script>" }` | 400 |
| CP-21 | Seguridad | GET | `{{baseUrl}}/api/v1/games/%27%20OR%201%3D1%20--` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 400 |
| CP-22 | Seguridad | GET | `{{baseUrl}}/api/v1/games/not-a-uuid` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 400 |
| CP-23 | REST | DELETE | `{{baseUrl}}/api/v1/ranking` | `Authorization: Bearer {{token_user1}}` | _(sin body)_ | 405 |
| CP-24 | REST | OPTIONS | `{{baseUrl}}/api/v1/users/me` | `Origin: https://example.test`, `Access-Control-Request-Method: GET`, `Access-Control-Request-Headers: Authorization,Content-Type` | _(sin body)_ | 200/204 |

## 6) Detalle por caso

### CP-01 — Crear partida 11x11
- **Precondición:** token válido de user1.
- **Validar:** status 201, `data.id` UUID, `data.estado`, `data.tableroTamano=11`.
- **Guardar:** `data.id` como `{{game_id}}`.

### CP-02 — Login válido
- **Precondición:** user1 existe y está ACTIVO.
- **Validar:** status 200, `data.accessToken`, `data.refreshToken`, `data.tokenType`.
- **Guardar:** tokens en environment.

### CP-03 — Obtener mi perfil
- **Validar:** 200, `data.correo` corresponde al usuario autenticado.

### CP-04 — Actualizar nombre
- **Validar:** 200, `data.nombre == "Nombre Actualizado"`.

### CP-05 — Obtener partida propia
- **Precondición:** `{{game_id}}` creada por user1.
- **Validar:** 200, `data.id`, `data.estado`, `data.tablero`.

### CP-06 — Eliminar cuenta
- **Precondición:** token de user4 + `X-Confirmation-Token` válido (obtenido con `POST /api/v1/auth/otp/verify` y OTP `123456`, propósito `ELIMINAR_CUENTA`).
- **Validar:** 204 No Content, sin body.

### CP-07 — Email malformado
- **Validar:** 400, body con `code`/`status`; no 500.

### CP-08 — Password corta
- **Validar:** 400 por validación DTO (`INVALID_PASSWORD_FORMAT` o `VALIDATION_ERROR`).

### CP-09 — Tablero inválido
- **Validar:** 400, mensaje indica que debe ser 11x11.

### CP-10 — Nombre con dígitos
- **Validar:** 400, nombre solo permite letras y espacios.

### CP-11 — JSON malformado
- **Body:** enviar texto malformado intencionalmente (no JSON válido). En Postman: Body → raw → JSON, escribir `{ "correo": "qa1@nordtafl.test", "password": `.
- **Validar:** 400 `INVALID_JSON` (antes del fix era 500 — H-01).

### CP-12 — Duplicado
- **Validar:** 409 `USER_ALREADY_EXISTS`.

### CP-13 — UUID inexistente
- **Validar:** 404, `code=GAME_NOT_FOUND` (o equivalente), cuerpo controlado.

### CP-14 — Unirse a propia partida
- **Precondición:** `waiting_game_id` es una partida ESPERANDO creada por user1 (sembrada en DB, porque `CreateGame` crea partidas vs bot en EN_CURSO).
- **Validar:** 409, `code=SAME_PLAYER`.

### CP-15 — Movimiento fuera de turno / no autorizado al turno
- **Precondición:** `game_started_id` EN_CURSO vs bot, turno defensor (user1). La request la hace user2 (no participa en el turno).
- **Validar:** 409 `NOT_YOUR_TURN`.

### CP-16 — Sin token
- **Validar:** 401, `code=UNAUTHORIZED`, mensaje genérico.

### CP-17 — Token alterado
- **Validar:** 401. El filtro JWT rechaza token inválido y el entry point responde 401.

### CP-18 — Refresh token como bearer
- **Validar:** 401. `validateAccessToken` rechaza tokens con `typ != access`.

### CP-19 — No participante (403)
- **Precondición:** user3 no es defensor ni atacante de `game_id`.
- **Validar:** 403 `NOT_PART_OF_GAME`.

### CP-20 — XSS en nombre
- **Validar:** 400; el DTO rechaza por regex `^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+$`.

### CP-21 — SQLi en path param
- **Validar:** 400 `INVALID_PARAMETER` (fix H-02). **Inspeccionar body:** no debe contener `exception`, `stacktrace`, `jdbc`, `sql`, `password`, `secret`, `org.postgresql`.
- **Nota:** Spring/JPA usan binding tipado; el valor nunca llega a SQL como consulta.

### CP-22 — No exposición de información
- **Validar:** 400 con `code`, `status`, `correlationId`. Ausencia de stack trace, nombres de tablas, credenciales o rutas internas sensibles.

### CP-23 — Método no permitido
- **Validar:** 405 `METHOD_NOT_ALLOWED` (fix H-03).

### CP-24 — CORS y tiempo de respuesta
- **Validar:** status 200 o 204; header `Access-Control-Allow-Origin` presente; tiempo < 1500 ms.
- **Nota:** CORS está configurado como `*` (H-05, aceptado para dev). Documentar en hallazgos.

## 7) Ejecución con Newman (evidencia automatizada)

```powershell
# Generar colección
node docs/testing/scripts/build-collection.js

# Ejecutar (después de seed/fixtures)
newman run docs/testing/NordTafl_QA_Collection.json -e docs/testing/reporte/qa-env.json `
  --reporters cli,json --reporter-json-export docs/testing/reporte/newman-results.json

# Generar matriz
node docs/testing/scripts/generar-matriz.js `
  docs/testing/reporte/newman-results.json docs/testing/casos/qa-cases.json docs/testing/Matriz_Pruebas_QA.md
```

## 8) Checklist de entrega

- [ ] `docs/testing/casos/qa-cases.json`
- [ ] `docs/testing/scripts/*`
- [ ] `docs/testing/NordTafl_QA_Collection.json`
- [ ] `docs/testing/Matriz_Pruebas_QA.md` con Obtenido/Estado actualizados
- [ ] `docs/testing/Hallazgos_QA.md`
- [ ] `docs/testing/evidencias/CP-01.png` ... `CP-24.png`
- [ ] Capturas muestran método, URL, status, body request/response
- [ ] Hallazgos reales documentados con honestidad (antes/después)
- [ ] Trazabilidad contra `docs/openapi.yaml`
