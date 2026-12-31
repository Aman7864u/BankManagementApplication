FROM node:24-alpine AS ui
WORKDIR /ui
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY bank-management-system/pom.xml .
COPY bank-management-system/src/ src/
COPY --from=ui /ui/dist/ src/main/resources/static/
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre
COPY --from=build /app/target/*.jar /app.jar
USER 10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=55","-jar","/app.jar"]
