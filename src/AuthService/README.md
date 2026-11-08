# AuthService

Сервис регистрации и авторизации пользователей с использованием gRPC и JWT.

## Технологии

- Java, Spring Boot
- PostgreSQL
- Gradle
- gRPC
- Protocol Buffers
- JWT

## Запуск проекта

1. Создать базу данных `authservice` в PostgreSQL.
2. Восстановить структуру и данные из `authservice.sql`.
3. Настроить переменные окружения для подключения к PostgreSQL.
4. Запустить приложение через IntelliJ IDEA или Gradle: `gradlew.bat bootRun`.

## Тестирование

Импортировать `AuthService.postman_collection.json` в Postman и выполнить запросы к запущенному приложению.