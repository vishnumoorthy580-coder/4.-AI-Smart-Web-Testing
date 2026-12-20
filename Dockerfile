
# Build the Java application
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

# Skip tests during cloud image building
RUN mvn -B clean package -DskipTests

# Runtime image with Chrome and Java
FROM selenium/standalone-chrome:4.55.0-20261212

WORKDIR /app

COPY --from=build /app/target/automation-engine-1.0-SNAPSHOT.jar /app/app.jar
COPY --from=build /app/src/main/resources /app/src/main/resources

USER root

RUN mkdir -p /app/src/main/reports \
    && chown -R seluser:seluser /app

USER seluser

ENV PORT=10000

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
