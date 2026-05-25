# Build: Spring Boot + React (Node baixado pelo frontend-maven-plugin)
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

RUN apk add --no-cache bash

COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY backend/pom.xml backend/
COPY backend/src backend/src
COPY frontend/package.json frontend/package-lock.json frontend/
COPY frontend/index.html frontend/vite.config.ts frontend/tsconfig.json frontend/tsconfig.node.json frontend/
COPY frontend/src frontend/src

RUN chmod +x mvnw && ./mvnw clean package -pl backend -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S flowpay && adduser -S flowpay -G flowpay
USER flowpay

COPY --from=build /app/backend/target/flowpay-backend-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
