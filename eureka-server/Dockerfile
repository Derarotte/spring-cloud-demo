FROM openjdk:17-jdk-slim

LABEL maintainer="microservices@example.com"
LABEL description="Eureka Server for Spring Cloud Microservices"

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY target/eureka-server-1.0.0.jar app.jar

EXPOSE 8761

ENV JAVA_OPTS="-Xmx512m -Xms256m"

HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8761/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]