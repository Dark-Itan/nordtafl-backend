# NordTafl Backend

API REST del backend de **NordTafl**, un juego de Hnefatafl multijugador por turnos. El servicio está construido con Kotlin + Spring Boot, arquitectura hexagonal por features, y cuenta con documentación OpenAPI, pipeline CI/CD y paquete de pruebas QA automatizadas.

[![CI/CD - NordTafl Backend](https://github.com/Dark-Itan/nordtafl-backend/actions/workflows/deploy.yml/badge.svg)](https://github.com/Dark-Itan/nordtafl-backend/actions/workflows/deploy.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)

## 🌐 Demo en Vivo (Entorno Cloud)

El proyecto cuenta con un despliegue temporal en la nube para pruebas rápidas.

| Servicio | Enlace / Detalle |
| :--- | :--- |
| **Backend (Railway)** | [https://nordtafl-backend-production.up.railway.app](https://nordtafl-backend-production.up.railway.app) |
| **Base de Datos (PostgreSQL)** | Alojada en Aiven (conexión segura vía SSL) |
| **Caché (Redis)** | Alojado en Aiven (conexión segura vía SSL) |

> **Nota:** Estos servicios en la nube se encuentran en su capa gratuita (Free Tier) con fines de demostración. Si el enlace no responde, se recomienda encarecidamente levantar el proyecto localmente usando Docker (ver sección de Inicio Rápido).
## Resumen

El backend expone la API de NordTafl para funcionalidades como autenticación, perfil de usuario, partidas, ranking y endpoints operativos. El contrato HTTP se documenta en OpenAPI/Swagger para evitar duplicación en este README.

**Evidencias QA (recomendado para revisión):**  
https://raw.githack.com/Dark-Itan/nordtafl-backend/main/docs/testing/evidencias/index.html

## Stack técnico

| Componente | Versión / detalle |
|---|---|
| Lenguaje | Kotlin 2.1.20 |
| Runtime | Java 21 (toolchain Gradle) |
| Framework | Spring Boot 3.3.4 |
| Build | Gradle (Kotlin DSL) |
| Base de datos | PostgreSQL 15 (Docker Compose local) |
| Cache / soporte | Redis 7 |
| Seguridad | Spring Security + JWT |
| API docs | Springdoc OpenAPI / Swagger UI |
| Pruebas | JUnit 5, MockK, Spring Test, Jacoco |
| QA automatizada | Newman (Postman CLI) + Playwright |
| Contenedores | Docker / Docker Compose |
| CI/CD | GitHub Actions + GHCR |

## Arquitectura

NordTafl Backend está diseñado con **Arquitectura Hexagonal (Ports & Adapters)** combinada con organización **Feature-First**. El objetivo es mantener el núcleo de negocio independiente de frameworks, facilitar pruebas y permitir que la infraestructura evolucione sin contaminar el dominio.

### Principios

- **Dominio independiente:** la lógica de negocio no depende de Spring, JPA, HTTP ni detalles de persistencia.
- **Dependencias hacia adentro:** `infrastructure -> application -> domain`. El dominio no conoce adapters.
- **Puertos explícitos:** los casos de uso definen contratos de entrada (`port/in`) y salida (`port/out`); los adapters los implementan.
- **Vertical slicing por feature:** cada feature agrupa su dominio, aplicación e infraestructura, reduciendo acoplamiento entre módulos.
- **Testabilidad por diseño:** el dominio y los casos de uso se pueden probar sin levantar el contexto completo.

### Capas y responsabilidades

| Capa | Responsabilidad | Puede depender de | No debe contener |
|---|---|---|---|
| `domain` | Modelo de negocio, reglas, value objects, puertos, excepciones de dominio | Kotlin/Java estándar, código del propio dominio | Spring, JPA, DTOs HTTP, anotaciones web |
| `application` | Orquestación de casos de uso, transacciones a nivel de aplicación, coordinación de puertos | `domain` | Controllers, entidades JPA, detalles de framework |
| `infrastructure` | Adapters REST, persistencia, seguridad, integraciones externas, configuración | `application`, `domain`, frameworks | Reglas de negocio |
| `shared` | Elementos transversales: seguridad, config, DTOs comunes, manejo de errores | Según su responsabilidad | Lógica de negocio de una feature |

### Flujo de una petición

```text
Cliente HTTP
    │
    ▼
Adapter In (Controller / DTO request)
    │  valida entrada y mapea a comando
    ▼
Port In (Caso de uso)
    │
    ▼
Application Service
    │  ejecuta reglas/orquestación
    ├──────────────► Port Out (Repositorio / Gateway / Servicio externo)
    │                        │
    │                        ▼
    │                 Adapter Out (JPA / Redis / API externa / etc.)
    │
    ▼
DTO response tipado
    │
    ▼
Respuesta HTTP
```

### Estructura por feature

```text
src/main/kotlin/com/nordtafl/
├── features/
│   └── <feature>/
│       ├── domain/
│       │   ├── model/          # Entidades y value objects
│       │   └── port/
│       │       ├── in/         # Contratos de casos de uso
│       │       └── out/        # Contratos de persistencia/integraciones
│       ├── application/        # Implementación de casos de uso
│       └── infrastructure/
│           └── adapter/
│               ├── in/         # REST controllers, DTOs, mappers
│               └── out/        # JPA, Redis, clientes externos
└── shared/
    ├── config/
    ├── security/
    ├── dto/
    └── exception/
```

## Inicio rápido

### Requisitos

- Java 21
- Docker Desktop + Docker Compose
- Git
- Node.js/npm *(opcional, solo para scripts de QA/docs)*

### 1. Configurar variables de entorno

Usa `.env.example` como referencia. No copies secretos reales al repositorio.

Variables típicas (ver `.env.example` y `application.properties`):

```env
DB_URL=jdbc:postgresql://localhost:5432/nordtafl
DB_USER=postgres
DB_PASSWORD=postgres
REDIS_URL=redis://localhost:6379
JWT_SECRET=...
BREVO_API_KEY=...
```

> Para QA automatizada local se puede usar `APP_RATE_LIMIT_ENABLED=false` al levantar Docker Compose, evitando falsos 429 por volumen de pruebas.

### 2. Levantar infraestructura y backend

```powershell
docker compose up -d --build
```

Esto levanta PostgreSQL, Redis, inicialización de esquemas y el backend.

### 3. Ejecutar en modo desarrollo (opcional)

Si prefieres correr la app fuera de contenedor, con infraestructura disponible:

```powershell
./gradlew.bat bootRun
```

En Linux/macOS:

```bash
./gradlew bootRun
```

### 4. URLs útiles

| Recurso | URL |
|---|---|
| API base | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Actuator health | http://localhost:8080/actuator/health |

## API y contrato

El contrato de la API se mantiene en OpenAPI/Swagger para evitar duplicación manual de endpoints:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **Especificación en repo:** [`docs/openapi.yaml`](./docs/openapi.yaml)
- **Colección Postman:** [`docs/NordTafl_Postman_Collection.json`](./docs/NordTafl_Postman_Collection.json)

## Pruebas

### Pruebas automatizadas (Gradle)

```powershell
./gradlew.bat test
```

El build genera reportes de pruebas y cobertura Jacoco en `build/reports/`.

### QA U4 (pruebas de servicios web)

El paquete de QA está en [`docs/testing/`](./docs/testing/) e incluye:

- Matriz de 24 casos: [`Matriz_Pruebas_QA.md`](./docs/testing/Matriz_Pruebas_QA.md)
- Hallazgos: [`Hallazgos_QA.md`](./docs/testing/Hallazgos_QA.md)
- Guía de ejecución: [`README.md`](./docs/testing/README.md)
- Casos fuente: [`casos/qa-cases.json`](./docs/testing/casos/qa-cases.json)
- Evidencias: `docs/testing/evidencias/CP-01.png` ... `CP-24.png`

**Galería de evidencias (acceso para revisión):**  
https://raw.githack.com/Dark-Itan/nordtafl-backend/main/docs/testing/evidencias/index.html

## CI/CD

El workflow de CI/CD está en [`.github/workflows/deploy.yml`](./.github/workflows/deploy.yml).

- **CI:** checkout, Java 21, Gradle, validación estática (ktlint informativo), tests y artefacto de cobertura.
- **CD (imagen):** build/push a GHCR en `push` a `main`.
- **Deploy:** job condicionado por `vars.DEPLOY_ENABLED == 'true'` y secretos de entorno.

Imagen publicada:

```text
ghcr.io/dark-itan/nordtafl-backend/nordtafl-backend
```

## Convenciones de desarrollo

- Mantener la regla de dependencias: la infraestructura depende de la aplicación/dominio, nunca al revés.
- No agregar lógica de negocio en controllers.
- No introducir dependencias de Spring/JPA/frameworks en `domain`.
- Mantener DTOs tipados en contratos REST.
- No versionar secretos; usar variables de entorno / GitHub Secrets.

## Estado actual

- Backend funcional con API REST y documentación OpenAPI/Swagger.
- Docker Compose para ejecución local.
- CI/CD con GitHub Actions y publicación en GHCR.
- QA U4 documentado con 24 casos, evidencias y hallazgos.

## Repositorio

- Código: https://github.com/Dark-Itan/nordtafl-backend
- Issues/PRs: usar el flujo normal de GitHub sobre el repositorio.
