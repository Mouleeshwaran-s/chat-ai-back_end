FROM eclipse-temurin:21-jdk-jammy as builder

WORKDIR /app

# Copy maven files first for better caching
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Download all dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
RUN ./mvnw package -DskipTests

# Create runtime image
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy the built jar file from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Copy configuration files
COPY src/main/resources/application.yml /app/application.yml
COPY src/main/resources/config.yml /app/config.yml

# Configure environment variables that can be overridden at runtime
ENV SPRING_PROFILES_ACTIVE=prod
ENV SERVER_PORT=8080

# Expose the application port
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "app.jar", "--spring.config.location=file:/app/application.yml"]