# ShopAPI

REST API для интернет-магазина бытовой техники.

## Технологии

- Java, Spring Boot
- PostgreSQL
- Gradle
- OpenAPI / Swagger

## Запуск проекта

1. Создать базу данных `shopapi` в PostgreSQL.
2. Восстановить структуру и данные из `shopapi.sql`.
3. Настроить переменные окружения `DB_USERNAME` и `DB_PASSWORD`.
4. Запустить приложение через IntelliJ IDEA или Gradle: gradlew.bat bootRun


## Документация API

После запуска приложения:

- Swagger UI: http://localhost:8080/swagger/index.html
- OpenAPI: http://localhost:8080/v3/api-docs

## Тестирование

Импортировать `ShopAPI.postman_collection.json` в Postman и выполнить запросы к запущенному приложению.
