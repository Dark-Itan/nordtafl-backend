# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Etapa 1: compilación
# ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Copiamos primero el wrapper y los archivos de Gradle para aprovechar la caché
COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts ./

# Normalizamos el final de línea y damos permisos de ejecución al wrapper
RUN sed -i 's/\r$//' gradlew \
    && chmod +x gradlew \
    && ./gradlew dependencies --no-daemon

# Código fuente
COPY src ./src

# Compila el jar ejecutable sin ejecutar tests
RUN ./gradlew build -x test --no-daemon

# ---------------------------------------------------------------------------
# Etapa 2: ejecución
# ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Usuario sin privilegios para ejecutar la aplicación
RUN addgroup -S nordtafl \
    && adduser -S nordtafl -G nordtafl \
    && mkdir -p /app/build/libs \
    && chown -R nordtafl:nordtafl /app

COPY --from=build --chown=nordtafl:nordtafl /app/build/libs/nordtafl.jar /app/build/libs/nordtafl.jar

USER nordtafl

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "build/libs/nordtafl.jar"]
