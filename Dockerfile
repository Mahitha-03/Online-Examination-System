FROM node:24-bookworm-slim AS frontend-build

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY index.html vite.config.js ./
COPY public/ public/
COPY src/ src/

RUN npm run build

FROM eclipse-temurin:25-jdk AS backend-build

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src/main/ src/main/

COPY --from=frontend-build /app/dist/ src/main/resources/static/

RUN ./mvnw clean package -Dmaven.test.skip=true

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=backend-build /app/target/online-examination-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]