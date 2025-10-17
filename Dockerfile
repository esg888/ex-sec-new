# Используем многоэтапную сборку
FROM openjdk:21-jdk-slim AS build

# Устанавливаем переменные для оптимизации Gradle :cite[3]:cite[5]
ENV GRADLE_OPTS="-Dorg.gradle.daemon=false -Dorg.gradle.caching=true -Dorg.gradle.parallel=true"
ENV GRADLE_USER_HOME=/cache/gradle

WORKDIR /workspace/app

# Копируем файлы конфигурации Gradle (для кэширования зависимостей)
COPY gradlew ./
COPY gradle gradle/
COPY build.gradle.kts ./
COPY settings.gradle.kts ./
COPY gradle.properties ./

# Даем права на выполнение gradlew
RUN chmod +x gradlew

# Скачиваем зависимости с использованием кэша :cite[10]
RUN --mount=type=cache,target=/cache/gradle ./gradlew dependencies --no-daemon --parallel

# Копируем исходный код
COPY src src

# Собираем приложение с использованием кэша
RUN --mount=type=cache,target=/cache/gradle ./gradlew build -x test --no-daemon --parallel

# Финальный образ
FROM openjdk:21-jdk-slim

# Устанавливаем временную зону
RUN apt-get update && \
    apt-get install -y tzdata && \
    rm -rf /var/lib/apt/lists/* && \
    ln -sf /usr/share/zoneinfo/Europe/Moscow /etc/localtime

WORKDIR /app

# Копируем собранный JAR из стадии сборки
COPY --from=build /workspace/app/build/libs/*.jar app.jar

# Оптимизация для контейнеризации
RUN java -Xshare:dump

# Запуск приложения с оптимизированными параметрами :cite[7]
ENTRYPOINT ["java", \
    "-server", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Xms256m", \
    "-Xmx512m", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-Dspring.profiles.active=docker", \
    "-jar", "app.jar"]