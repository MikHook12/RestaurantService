# Restaurant — ДЗ №3. Основы БД

Учебный проект стажировки «Лига цифровой экономики».
Два Spring Boot сервиса, у каждого своя база PostgreSQL в Docker.

Технологии: Java 21, Spring Boot 4.1.2, Maven, PostgreSQL 16, Liquibase,
Docker Compose, Spring Web MVC и Actuator.

## Что реализовано

- PostgreSQL для официанта и кухни запускаются через Docker Compose.
- Миграции создают схемы, таблицы, первичные и внешние ключи по заданию.
- В `waiter-service` Liquibase выполняет миграции при старте приложения.
- В `kitchen-service` миграции выполняются отдельно через Maven-плагин.

В схеме `waiter` создаются таблицы `waiter_account`, `waiter_order`, `menu`
и `order_positions`.

В схеме `kitchen` создаются таблицы `kitchen_order`, `dish` и `order_to_dish`.
В `order_to_dish` используется составной первичный ключ из `kitchen_order_id`
и `dish_id`.

В каждом сервисе файлы миграций находятся в `src/main/resources/db/changelog/`.
Главный файл `db.changelog-master.xml` подключает две миграции: создание схемы
и создание таблиц со связями. Автор миграций — `Mikhail`.
Liquibase хранит историю выполнения и пропускает уже применённые миграции.
У применённых миграций не следует менять `id`, `author`, путь и содержимое;
новые изменения добавляются отдельными миграциями.

## Подготовка

Нужны JDK 21, Maven и запущенный Docker Desktop.
Все команды ниже выполняются из корня проекта в терминале zsh или bash.
Проверь, что `mvn -version` показывает Java 21.

Создай файл `.env` в корне проекта со своими параметрами:

```dotenv
WAITER_DB=waiter_db
WAITER_DB_USER=waiter_user
WAITER_DB_PASSWORD=your_waiter_password

KITCHEN_DB=kitchen_db
KITCHEN_DB_USER=kitchen_user
KITCHEN_DB_PASSWORD=your_kitchen_password
```

Файл `.env` исключён из Git. При существующих данных PostgreSQL используй
параметры, с которыми базы были созданы: изменение `.env` само по себе
не меняет имена баз, пользователей и пароли в PostgreSQL.

## Сборка и запуск

Собери проект с тестами:

```bash
mvn clean install
```

`install` также сохраняет родительский POM и BOM в локальный репозиторий Maven.
Они нужны для отдельного запуска плагина в модуле кухни.
Тесты используют H2 в памяти, поэтому для сборки PostgreSQL не требуется.
Тест официанта дополнительно проверяет миграции и внешние ключи;
тест кухни проверяет поднятие Spring-контекста.

Запусти обе базы и дождись их готовности:

```bash
docker compose up -d --wait waiter-postgres kitchen-postgres
```

Передай переменные из `.env` в текущий терминал и выполни миграции кухни:

```bash
set -a
source .env
set +a

mvn -pl kitchen-service liquibase:update
```

Плагин подключается к PostgreSQL кухни через `localhost:25432`.
Он берёт имя базы, пользователя и пароль из переменных `KITCHEN_DB`,
`KITCHEN_DB_USER` и `KITCHEN_DB_PASSWORD`.

Контейнеры перезапускаются при ошибке не более пяти раз.

Запусти приложения:

```bash
docker compose up -d --build waiter-service kitchen-service
```

Dockerfile используют JAR, собранные Maven. При запуске официанта Liquibase
автоматически создаст его схему и таблицы. Приложение кухни подключится к базе,
подготовленной Maven-плагином. Повторно запускать плагин нужно при добавлении
новых миграций кухни; обычная сборка миграции кухни не выполняет.

## Проверка работы

```bash
docker compose ps
curl http://localhost:18080/actuator/health
curl http://localhost:28080/actuator/health
```

Оба приложения должны вернуть `"status":"UP"`, базы должны иметь статус `healthy`.
Внутри контейнеров приложения работают на порту 8080.
С компьютера официант доступен на 18080, кухня на 28080.
Порты PostgreSQL: 15432 для официанта и 25432 для кухни.

Логи можно посмотреть командой:

```bash
docker compose logs -f waiter-service kitchen-service
```

Файлы логов находятся в `waiter-service/logs/` и `kitchen-service/logs/`.
Данные PostgreSQL сохраняются в именованных томах `waiter-data` и `kitchen-data`.
Томами управляет Docker; папки `pgdata` внутри проекта не используются.

## Остановка

```bash
docker compose down
```

Контейнеры и сеть удаляются, именованные тома с данными БД и папки с логами сохраняются.
`docker compose down -v` удаляет тома вместе с данными; для обычной остановки используй команду без `-v`.
