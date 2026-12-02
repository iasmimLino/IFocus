# ---------- Etapa 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
# Os testes devem ser executados antes (./mvnw test); aqui so empacota.
RUN mvn -B -DskipTests -Dasciidoctor.skip=true package

# ---------- Etapa 2: runtime ----------
FROM eclipse-temurin:17-jre
RUN useradd --system --uid 10001 --home-dir /app --shell /usr/sbin/nologin ifocus \
    && mkdir -p /app /data \
    && chown -R ifocus:ifocus /app /data
WORKDIR /app
COPY --from=build /build/target/*.jar /app/app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN sed -i 's/\r$//' /app/docker-entrypoint.sh && chmod +x /app/docker-entrypoint.sh

# Producao: perfil prod, banco H2 em arquivo no volume /data.
ENV SPRING_PROFILES_ACTIVE=prod \
    IFOCUS_DB_PATH=/data/ifocus \
    IFOCUS_BACKUP_DIR=/data/backups \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080
ENTRYPOINT ["/app/docker-entrypoint.sh"]
