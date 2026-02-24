FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Копируем pom.xml и скачиваем зависимости
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline

# Копируем исходники и собираем
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Финальный образ
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Копируем собранный jar
COPY --from=build /app/target/*.jar app.jar

# Открываем порт
EXPOSE 8080

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]