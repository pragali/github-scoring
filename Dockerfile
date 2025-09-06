# ===== Stage 1: Build with Maven =====
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Set working dir
WORKDIR /app


# Copy pom and source code
COPY pom.xml .
COPY src ./src

# Package the app (skip tests for faster build)
RUN mvn clean package -DskipTests

# ===== Stage 2: Run with JRE =====
FROM eclipse-temurin:17-jre-jammy

# Add a non-root user for security
RUN useradd -ms /bin/bash springuser

# Set working dir
WORKDIR /app

# Copy jar from builder
COPY --from=builder /app/target/*.jar app.jar

# Fix ownership so springuser can write into /app
RUN chown -R springuser:springuser /app

# Use non-root user
USER springuser

# Expose Spring Boot default port
EXPOSE 8080

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
