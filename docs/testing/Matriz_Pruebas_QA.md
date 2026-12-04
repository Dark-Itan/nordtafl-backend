# Matriz de Pruebas QA - NordTafl (U4)

**Fecha de ejecución:** 2026-12-04T05:04:14.623Z
**Herramienta:** Newman (Postman CLI)
**Base URL:** http://localhost:8080

| ID | Categoría | Caso de prueba | Endpoint | Esperado | Obtenido | Estado | Evidencia |
|---|---|---|---|---:|---:|:---:|---|
| CP-01 | Funcional | Crear partida 11x11 | `POST /api/v1/games` | 201 | 201 | ✅ PASS | [PEGAR CAPTURA CP-01 AQUÍ] |
| CP-02 | Funcional | Login con credenciales válidas | `POST /api/v1/auth/login` | 200 | 200 | ✅ PASS | [PEGAR CAPTURA CP-02 AQUÍ] |
| CP-03 | Funcional | Obtener mi perfil autenticado | `GET /api/v1/users/me` | 200 | 200 | ✅ PASS | [PEGAR CAPTURA CP-03 AQUÍ] |
| CP-04 | Funcional | Actualizar nombre de perfil | `PUT /api/v1/users/me` | 200 | 200 | ✅ PASS | [PEGAR CAPTURA CP-04 AQUÍ] |
| CP-05 | Funcional | Obtener detalles de partida propia | `GET /api/v1/games/{{game_id}}` | 200 | 200 | ✅ PASS | [PEGAR CAPTURA CP-05 AQUÍ] |
| CP-06 | Funcional | Eliminar cuenta con confirmation token | `DELETE /api/v1/users/me` | 204 | 204 | ✅ PASS | [PEGAR CAPTURA CP-06 AQUÍ] |
| CP-07 | Tipos/Esquema | Registro con email malformado | `POST /api/v1/auth/register` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-07 AQUÍ] |
| CP-08 | Tipos/Esquema | Registro con password corta (<12) | `POST /api/v1/auth/register` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-08 AQUÍ] |
| CP-09 | Tipos/Esquema | Crear partida con tableroTamano inválido | `POST /api/v1/games` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-09 AQUÍ] |
| CP-10 | Tipos/Esquema | Actualizar perfil con nombre con dígitos | `PUT /api/v1/users/me` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-10 AQUÍ] |
| CP-11 | Tipos/Esquema | Login con JSON malformado | `POST /api/v1/auth/login` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-11 AQUÍ] |
| CP-12 | Lógica/Negocio | Registro con correo duplicado ACTIVO | `POST /api/v1/auth/register` | 409 | 409 | ✅ PASS | [PEGAR CAPTURA CP-12 AQUÍ] |
| CP-13 | Lógica/Negocio | Obtener partida con UUID inexistente | `GET /api/v1/games/00000000-0000-0000-0000-000000000099` | 404 | 404 | ✅ PASS | [PEGAR CAPTURA CP-13 AQUÍ] |
| CP-14 | Lógica/Negocio | Unirse a la propia partida | `POST /api/v1/games/{{waiting_game_id}}/join` | 409 | 409 | ✅ PASS | [PEGAR CAPTURA CP-14 AQUÍ] |
| CP-15 | Lógica/Negocio | Movimiento fuera de turno / jugador no autorizado al turno | `POST /api/v1/games/{{game_started_id}}/move` | 409 | 409 | ✅ PASS | [PEGAR CAPTURA CP-15 AQUÍ] |
| CP-16 | Seguridad | Acceso a endpoint protegido sin token | `GET /api/v1/users/me` | 401 | 401 | ✅ PASS | [PEGAR CAPTURA CP-16 AQUÍ] |
| CP-17 | Seguridad | Acceso con token JWT alterado | `GET /api/v1/users/me` | 401 | 401 | ✅ PASS | [PEGAR CAPTURA CP-17 AQUÍ] |
| CP-18 | Seguridad | Uso de refresh token como Bearer de acceso | `GET /api/v1/users/me` | 401 | 401 | ✅ PASS | [PEGAR CAPTURA CP-18 AQUÍ] |
| CP-19 | Seguridad | Usuario no participante accede a partida ajena | `GET /api/v1/games/{{game_id}}` | 403 | 403 | ✅ PASS | [PEGAR CAPTURA CP-19 AQUÍ] |
| CP-20 | Seguridad | XSS en nombre de perfil es rechazado | `PUT /api/v1/users/me` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-20 AQUÍ] |
| CP-21 | Seguridad | SQLi en parámetro de ruta no expone BD | `GET /api/v1/games/%27%20OR%201%3D1%20--` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-21 AQUÍ] |
| CP-22 | Seguridad | Respuesta de error no expone trazas ni credenciales | `GET /api/v1/games/not-a-uuid` | 400 | 400 | ✅ PASS | [PEGAR CAPTURA CP-22 AQUÍ] |
| CP-23 | REST | Método HTTP no permitido | `DELETE /api/v1/ranking` | 405 | 405 | ✅ PASS | [PEGAR CAPTURA CP-23 AQUÍ] |
| CP-24 | REST | CORS preflight y tiempo de respuesta aceptable | `OPTIONS /api/v1/users/me` | 200 | 200 | ✅ PASS | [PEGAR CAPTURA CP-24 AQUÍ] |

## Resumen

- **Total:** 24
- **PASS:** 24
- **FAIL:** 0
- **Tasa de éxito:** 100.0%

> Las capturas de pantalla deben insertarse en la columna Evidencia, nombradas `CP-XX.png` dentro de `docs/testing/evidencias/`.
