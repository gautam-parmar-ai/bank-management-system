# Builds the backend, then keeps only what is needed to run it.

# --- Step 1: build the application ---
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
# The cache keeps downloaded libraries between builds. GitHub runs the tests, not this file.
RUN --mount=type=cache,target=/root/.m2 mvn --batch-mode package -DskipTests

# --- Step 2: run it, without Maven or the source code ---
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home bank
COPY --from=build /app/target/bank-management-system-*.jar app.jar
# Never run as root: if someone breaks in, they get as little as possible
USER bank
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
