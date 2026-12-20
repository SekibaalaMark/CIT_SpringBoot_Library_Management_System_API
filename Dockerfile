
# ---- Stage 1: Build the application ----
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration first
COPY pom.xml .

# Download dependencies
RUN mvn -B dependency:go-offline

# Copy application source code
COPY src ./src

# Build the executable Spring Boot JAR
RUN mvn -B package -DskipTests

# ---- Stage 2: Run the application ----
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create a non-root user
RUN groupadd --system spring \
    && useradd --system --gid spring spring

# Copy the executable JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Run as a non-root user
USER spring

# Document the application's port
EXPOSE 8080

# Start Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
