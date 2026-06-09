# Multi-stage build for production-optimized image
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy Maven files
COPY pom.xml .
RUN mvn dependency:resolve

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

# Set metadata
LABEL maintainer="Sai Praneetha Nissankararao"
LABEL description="Enterprise AI Gateway - Secure intermediary for LLM integration"
LABEL version="1.0.0"

# Create non-root user for security
RUN addgroup -g 1001 appgroup && \
    adduser -D -u 1001 -G appgroup appuser

# Set working directory
WORKDIR /app

# Copy JAR from builder
COPY --from=builder /build/target/enterprise-ai-gateway-1.0.0.jar application.jar

# Create logs directory
RUN mkdir -p logs && chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Run application with memory optimization
# Using Virtual Threads: -XX:+UseVirtualThreads
# Garbage collection: -XX:+UseG1GC
# Memory settings: -Xms512m -Xmx2g
ENTRYPOINT ["java", \
    "-server", \
    "-Xms512m", \
    "-Xmx2g", \
    "-XX:+UseG1GC", \
    "-XX:MaxGCPauseMillis=200", \
    "-XX:+UseStringDeduplication", \
    "-XX:+ParallelRefProcEnabled", \
    "-Dfile.encoding=UTF-8", \
    "-Duser.timezone=UTC", \
    "--enable-preview", \
    "-jar", \
    "application.jar"]
