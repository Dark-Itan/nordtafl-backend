# 🛡️ NordTafl - Constitución del Backend (AGENTS.md)

Este documento es la referencia definitiva para cualquier Agente de IA que trabaje en el backend de NordTafl.

## 1. Contexto del Proyecto
- **Lenguaje:** Kotlin + Spring Boot.
- **Arquitectura:** Hexagonal Pura organizada por Features.
- **Base de Datos:** PostgreSQL (Aiven) + Redis (Aiven Valkey).
- **Estado:** Proyecto estable, funcional y en fase de triaje de entrega (3 días).

## 2. Prohibiciones Absolutas (Reglas de Oro)
- **🚫 Prohibido Spring en el Dominio:** El paquete `domain/` NO puede importar nada de Spring (`@Service`, `@Component`, `@Entity`, `@Autowired`), JPA, Jackson, ni clases de HTTP.
- **🚫 Prohibido Lógica en Controladores:** Los controladores (`infrastructure/.../rest/`) solo reciben peticiones, validan DTOs y delegan a los Casos de Uso. Cero lógica de negocio.
- **🚫 Prohibido Map/Any en Respuestas:** Todos los endpoints deben devolver DTOs tipados. No usar `ResponseEntity<Any>` ni `Map<String, Any>`.
- **🚫 Prohibido Quemar Secretos:** Nada de contraseñas, API Keys o JWT_SECRET hardcodeados en `application.properties`. Todo va por variables de entorno (`.env`).
- **🚫 Prohibido Tocar Features Existentes:** Si se va a modificar un feature, se debe hacer de forma quirúrgica, sin romper contratos públicos.
- **🚫 Prohibido Catch Genérico en Dominio/Aplicación:** No usar `catch (e: Exception)` en los servicios. Usar excepciones tipadas (`ValidationException`, `ResourceNotFoundException`).

## 3. Estructura de un Feature (Ejemplo: `profile`)
- `domain/model/` (Entidades puras)
- `domain/port/in/` (Casos de uso / Interfaces)
- `domain/port/out/` (Puertos de salida para BD, APIs, etc.)
- `application/` (Implementación de los Casos de Uso)
- `infrastructure/adapter/in/rest/` (Controladores y DTOs)
- `infrastructure/adapter/out/persistence/` (Adaptadores JPA)
- `infrastructure/adapter/out/...` (Adaptadores Redis, Email, etc.)

## 4. Flujo de Trabajo del Agente
1. **Planificar antes de escribir:** El agente debe proponer un plan detallado (archivos a tocar, lógica) y esperar aprobación.
2. **Cambios Quirúrgicos:** Modificar solo los archivos estrictamente necesarios para la tarea actual.
3. **Auditoría:** Al terminar, el agente debe verificar que no se violó ninguna regla de este archivo.

## 5. Deuda Técnica Pendiente (Triaje de Entrega)
- [ ] Quitar `rol` de `RegisterRequest` (forzar rol `jugador`).
- [ ] JWT: Agregar `typ="access"` y rechazar `use="single"` en el filtro.
- [ ] Alinear contraseña a 12 chars en DTOs y Value Object.
- [ ] Redis: Usar `setIfAbsent` en el `jti` de `DeleteAccountService`.
- [ ] Tablero: Validar que solo sea de 11x11 en `CreateGameRequest`.
- [ ] Fix: Argumentos invertidos en excepciones.
- [ ] Fix: `@Version` en `GameJpaEntity` para evitar corrupción de turnos.

---
**Nota:** Si alguna instrucción del usuario contradice estas reglas, el agente debe advertir sobre la violación arquitectónica antes de proceder.