FROM openjdk:17-jdk-slim

LABEL maintainer="microservices@example.com"
LABEL description="Order Service for Spring Cloud Microservices"

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY target/order-service-1.0.0.jar app.jar

EXPOSE 8082

ENV JAVA_OPTS="-Xmx1g -Xms512m"

HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8082/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]