# Stage 1: Build Stage
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copy pom.xml to cache dependencies layer
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and package executable JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime Stage
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app

# Create non-root system group and user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Create uploads directory and grant non-root user permissions
RUN mkdir -p /app/uploads && chown -R appuser:appgroup /app

# Copy packaged JAR from build stage
COPY --from=builder /app/target/ResumeAnalyzerApp-0.0.1-SNAPSHOT.jar app.jar

# Switch to non-root user
USER appuser

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
