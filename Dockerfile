# Simplified multi-stage build
FROM node:18-alpine AS frontend-builder

WORKDIR /app/frontend

# Copy package files
COPY frontend/package*.json ./

# Install dependencies (including dev dependencies for build)
RUN npm install

# Copy source and build
COPY frontend/ ./
RUN npm run build

# Backend build stage
FROM eclipse-temurin:17-jdk AS backend-builder

WORKDIR /app

# Copy Gradle files
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Make gradlew executable
RUN chmod +x gradlew

# Download dependencies
RUN ./gradlew dependencies --no-daemon

# Copy source code
COPY src src

# Copy frontend build
COPY --from=frontend-builder /app/frontend/build src/main/resources/static

# Build application
RUN ./gradlew build --no-daemon

# Runtime stage
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy built JAR
COPY --from=backend-builder /app/build/libs/credit-calculator-0.0.1-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Run application
CMD ["java", "-jar", "app.jar"]
