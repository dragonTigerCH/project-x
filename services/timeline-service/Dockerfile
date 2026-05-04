FROM gradle:8.11-jdk21 AS builder
WORKDIR /app

# Copy Gradle wrapper and build files
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Copy parent services build file
COPY services/build.gradle.kts services/

# Copy all service sources (needed for multi-module gradle build)
COPY services/user-service services/user-service
COPY services/tweet-service services/tweet-service
COPY services/timeline-service services/timeline-service

# Build the application
RUN ./gradlew :services:timeline-service:bootJar -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the built JAR from builder stage
COPY --from=builder /app/services/timeline-service/build/libs/*.jar app.jar

EXPOSE 8082

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8082/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
