FROM node:22-bookworm-slim AS web
WORKDIR /build
COPY package*.json ./
RUN npm ci
COPY ui ui
COPY index.html tsconfig.json ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml demo.webm .
COPY src src
COPY --from=web /build/dist dist
RUN mvn -B clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/salary-1.0.jar app.jar
ENV SERVER_ADDRESS=0.0.0.0 SPRING_DATASOURCE_URL=jdbc:h2:file:/data/acme SERVER_SERVLET_SESSION_COOKIE_SECURE=true
ENTRYPOINT ["sh","-ec","test -n \"$HR_PASSWORD\" && test -w /data || { echo 'Set HR_PASSWORD and mount /data'; exit 1; }; exec java -Xmx256m -jar app.jar"]
