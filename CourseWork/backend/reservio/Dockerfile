# Build stage
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

RUN mkdir -p /tmp && chmod 777 /tmp

# Копируем всё, что нужно для запуска gradlew
COPY gradle ./gradle
COPY gradlew .
COPY build.gradle .
COPY settings.gradle .

# Делаем gradlew исполняемым (важно для Linux-образа!)
RUN chmod +x gradlew

# Копируем исходный код
COPY src ./src

# Собираем JAR (без тестов)
RUN ./gradlew clean bootJar -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Создаём непривилегированного пользователя
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Копируем JAR из build-стадии
COPY --from=build /app/build/libs/*.jar app.jar

# Меняем владельца
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]