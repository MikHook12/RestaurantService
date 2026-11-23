# Restaurant

Учебный проект стажировки «Лига цифровой экономики»: два Spring Boot сервиса
и отдельная PostgreSQL для каждого. ДЗ №1 — каркас проекта, ДЗ №2 — Docker.

Технологии: Java 21, Spring Boot 4.1.2, Maven, Spring Web MVC, Actuator,
Docker Compose и PostgreSQL 16.

## Модули и порты

- `bom` — управление версиями зависимостей.
- `waiter-service` — сервис официанта.
- `kitchen-service` — сервис кухни.

| Сервис Compose | Контейнер | Порт на компьютере | Порт внутри контейнера |
|---|---|---|---|
| `waiter-service` | `waiter-service` | 18080 | 8080 |
| `kitchen-service` | `kitchen-service` | 28080 | 8080 |
| `waiter-postgres` | `waiter_db` | 15432 | 5432 |
| `kitchen-postgres` | `kitchen_db` | 25432 | 5432 |

При завершении с ошибкой контейнеры перезапускаются не более пяти раз.

Все контейнеры используют сеть `restaurant-network` типа `bridge`.
Приложения запускаются после успешного healthcheck соответствующей БД.
Параметры подключения передаются приложениям, но JDBC-подключение пока не реализовано.

## Настройка

Нужны JDK 21, Maven и запущенный Docker. Все команды выполняются из корня проекта.

Создай в корне файл `.env` и укажи свои пароли вместо примеров:

```dotenv
WAITER_DB=waiter_db
WAITER_DB_USER=waiter_user
WAITER_DB_PASSWORD=your_waiter_password

KITCHEN_DB=kitchen_db
KITCHEN_DB_USER=kitchen_user
KITCHEN_DB_PASSWORD=your_kitchen_password
```

Файл `.env` не добавляется в Git. Параметры инициализации PostgreSQL применяются
при первом запуске с пустой папкой данных; изменение `.env` не переименовывает существующую БД.

## Сборка и запуск

Проверь, что `mvn -version` показывает Java 21, затем выполни:

```bash
mvn clean package
docker compose up -d --build
```

Maven запускает тесты поднятия Spring-контекста обоих сервисов и собирает JAR.
Dockerfile копируют эти готовые JAR в контейнеры.

## Проверка

```bash
docker compose ps
curl http://localhost:18080/actuator/health
curl http://localhost:28080/actuator/health
```

Оба HTTP-запроса должны вернуть поле `"status":"UP"`, а контейнеры БД — статус `healthy`.

Просмотр логов:

```bash
docker compose logs -f
```

Файлы логов находятся в `waiter-service/logs/` и `kitchen-service/logs/`.
Данные БД сохраняются в именованных томах `waiter-data` и `kitchen-data`.
Томами управляет Docker, папки с данными PostgreSQL внутри проекта не требуются.
Файлы логов не добавляются в Git.

## Остановка

```bash
docker compose down
```

Контейнеры и сеть будут удалены, именованные тома с данными БД и папки с логами сохранятся.
`docker compose down -v` удаляет тома вместе с данными — для обычной остановки эта команда не нужна.
