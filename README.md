# Restaurant

ДЗ №1 стажировки «Лига цифровой экономики» — каркас проекта с двумя сервисами.

Технологии: Java 21, Spring Boot 4.1.2, Maven, Spring Web MVC и Actuator.

## Модули

- `bom` — управление версиями зависимостей.
- `waiter-service` — сервис официанта, порт 8081.
- `kitchen-service` — сервис кухни, порт 8082.

Настройки сервисов находятся в `src/main/resources/application.yml` каждого модуля.

## Сборка

Нужны Java 21 и Maven. Все команды выполняются из корня проекта.

```bash
mvn clean package
```

При сборке запускаются тесты поднятия Spring-контекста обоих сервисов.

## Запуск

После сборки запустите сервисы в двух отдельных терминалах:

```bash
java -jar waiter-service/target/waiter-service-0.0.1-SNAPSHOT.jar
```

```bash
java -jar kitchen-service/target/kitchen-service-0.0.1-SNAPSHOT.jar
```

## Проверка

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

В обоих ответах должно быть `"status":"UP"`.
Остановка сервиса — `Ctrl+C` в его терминале.
