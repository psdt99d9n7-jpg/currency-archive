# Архив курсов валют

Сервис хранения и просмотра истории курсов валют к рублю. Три микросервиса на Java,
API Gateway, PostgreSQL и Redis, всё запускается одной командой через Docker Compose.

## Сценарий

1. Добавить валюты в справочник.
2. Внести курсы на даты.
3. Получить историю, сводку по валюте и конвертацию.

## Сервисы

| Сервис | Порт внутри сети | Отвечает за | Обращается к |
|--------|------------------|-------------|--------------|
| gateway | 80 (наружу 8080) | вход и маршрутизация | всем трём сервисам |
| currency-service | 8081 | справочник валют | PostgreSQL |
| rates-service | 8082 | история курсов | PostgreSQL, currency-service |
| analytics-service | 8083 | сводка и конвертация | currency-service, rates-service, Redis |
| db | 5432 | хранение данных | |
| redis | 6379 | кэш сводок | |

## Технологии

Java 17, Spring Boot 3.3 (Web, Data JPA, Validation, Data Redis), Maven, PostgreSQL 16,
Redis 7, nginx, Docker, Docker Compose.

## Запуск

```bash
docker compose up --build -d
docker compose ps
docker compose logs
```

Первый запуск занимает несколько минут: Maven скачивает зависимости. После старта
контейнеров подождите 10–15 секунд, пока поднимется Spring.

Остановка: `docker compose down`. Вместе с данными: `docker compose down -v`.

## API (всё через http://localhost:8080)

| Метод | URL | Что делает |
|-------|-----|------------|
| GET | /health | проверка gateway |
| GET | /currencies, /currencies/{code} | справочник |
| POST | /currencies | добавить валюту |
| PUT | /currencies/{code} | переименовать |
| GET | /rates, /rates?currency=USD, /rates/{id} | курсы |
| POST | /rates | добавить курс |
| PUT | /rates/{id} | изменить |
| DELETE | /rates/{id} | удалить |
| GET | /analytics/summary/{code} | сводка, заголовок `X-Cache` показывает, из кэша ли ответ |
| GET | /analytics/convert?from=USD&to=EUR&amount=100 | конвертация по последним курсам |

Коды ошибок: 400 неверные данные, 404 не найдено, 409 такая запись уже есть,
422 валюты нет в справочнике, 503 соседний сервис недоступен.

## Взаимодействие сервисов

- rates-service перед сохранением курса спрашивает currency-service, есть ли валюта.
- analytics-service берёт название из currency-service и историю из rates-service.

Все вызовы идут по HTTP внутри сети `appnet` по именам сервисов.

## Данные и настройки

PostgreSQL одна на систему, данные лежат в volume `db_data`. Адреса, порты, доступ к базе
и время жизни кэша задаются в `environment` в `docker-compose.yml`.

## Проверка

```bash
./docs/requests.sh
```

| Файл | Что в нём |
|------|-----------|
| [docs/requests.sh](docs/requests.sh) | curl-запросы сценария |
| [docs/api-check.txt](docs/api-check.txt) | ответы на эти запросы на пустой базе |
| [docs/compose-ps.txt](docs/compose-ps.txt) | запущенные контейнеры |
| [docs/compose-logs.txt](docs/compose-logs.txt) | логи всех сервисов |
| [docs/persistence-check.txt](docs/persistence-check.txt) | данные после `down` и `up` |
| [docs/failure-check.txt](docs/failure-check.txt) | остановка currency-service и Redis |

## Архитектура

Исходник: [docs/architecture.drawio](docs/architecture.drawio).
Описание компонентов: [../architecture](../architecture).

![Архитектура C4](docs/architecture.png)
