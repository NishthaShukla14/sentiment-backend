# ─────────────────────────────────────────────────────────────────────────────
# Stage 1: Build
#   Uses the official Maven + JDK 17 image to compile and package the fat JAR.
# ─────────────────────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy POM first (layer-cached — only re-downloads deps when pom.xml changes)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests -B

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2: Run
#   Lean JRE-only image — no Maven, no source code in the final image.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the fat JAR from the build stage
COPY --from=build /app/target/sentiment-backend-1.0.0.jar app.jar

# Render sets PORT automatically; default to 8080 for local Docker runs
ENV PORT=8080
EXPOSE 8080

# Use exec form for proper signal handling (graceful shutdown)
ENTRYPOINT ["java", "-jar", "app.jar"]
