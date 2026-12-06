FROM gradle:9.3.0-jdk25-corretto AS base
WORKDIR /app

COPY build.gradle settings.gradle ./
COPY gradle ./gradle
RUN gradle dependencies --no-daemon

FROM base AS dev
COPY . .

FROM dev AS build
RUN gradle bootJar --no-daemon

FROM eclipse-temurin:25-jre-alpine AS production
WORKDIR /app

RUN addgroup -S app && adduser -S -G app app

COPY --chown=app:app --from=build /app/build/libs/*.jar app.jar

USER app
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
