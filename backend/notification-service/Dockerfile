# syntax=docker/dockerfile:1
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY backend/api-gateway/pom.xml backend/api-gateway/pom.xml
COPY backend/catalog-service/pom.xml backend/catalog-service/pom.xml
COPY backend/customer-service/pom.xml backend/customer-service/pom.xml
COPY backend/cart-service/pom.xml backend/cart-service/pom.xml
COPY backend/inventory-service/pom.xml backend/inventory-service/pom.xml
COPY backend/order-service/pom.xml backend/order-service/pom.xml
COPY backend/payment-service/pom.xml backend/payment-service/pom.xml
COPY backend/notification-service/pom.xml backend/notification-service/pom.xml
RUN mvn -q -pl backend/notification-service -am dependency:go-offline -DskipTests || true
COPY backend/notification-service/src backend/notification-service/src
RUN mvn -q -pl backend/notification-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S techstore && adduser -S techstore -G techstore && apk add --no-cache wget
COPY --from=build /workspace/backend/notification-service/target/notification-service.jar app.jar
USER techstore
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70.0 -XX:+UseG1GC"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
