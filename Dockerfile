# Dockerfile — contenido-service (API de contenido de Cine & Teatro)
# Compilación multi-etapa: build con Maven/JDK 21 y ejecución con JRE 21 (no root).

# ===== Etapa 1: build =====
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -B -DskipTests package

# ===== Etapa 2: ejecución =====
FROM eclipse-temurin:21-jre-noble
WORKDIR /app
RUN sed -i 's|http://|https://|g' /etc/apt/sources.list.d/ubuntu.sources \
    && apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && install -d -o 10001 -g 10001 -m 0750 /app/data
# Proyecto de un solo módulo: el jar sale en target/ (comodín para no atarse a la versión)
COPY --from=build /src/target/contenido-service-*.jar /app/app.jar
# Ejecución como usuario no root (buena práctica de seguridad)
USER 10001:10001
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
