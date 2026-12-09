# Multi-stage image of the web module (Spring Boot fat jar with core and persistence inside).
# Build:  docker build -t mpf-kolpakov-web .
# Run:    docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://HOST:5432/DB \
#                    -e SPRING_DATASOURCE_USERNAME=... -e SPRING_DATASOURCE_PASSWORD=... mpf-kolpakov-web

# ====== build stage: Maven + JDK 17 ======
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# 1) only the POM files -> dependencies are downloaded into a cached layer
#    (the layer is rebuilt only when a pom.xml changes, not on every code change)
COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY persistence/pom.xml persistence/pom.xml
COPY web/pom.xml web/pom.xml
# own modules are not built yet, so go-offline may fail on them: the step is only a cache warm-up
RUN mvn -B -q dependency:go-offline || true

# 2) sources of the three modules and the build of web with the modules it depends on (-am)
COPY core core
COPY persistence persistence
COPY web web
# tests already ran in GitHub Actions (against PostgreSQL), here only the jar is packaged
RUN mvn -B -pl web -am package -DskipTests

# ====== runtime stage: only JRE + the jar ======
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# the application does not need root rights
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /app/web/target/web.jar app.jar

# Render passes PORT (server.port=${PORT:8080}); 8080 for local docker run
EXPOSE 8080
# 75% of the container memory for the heap (free Render instance has 512 MB), Kyiv time for comments
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=Europe/Kyiv"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
