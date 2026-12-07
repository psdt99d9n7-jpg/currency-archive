# Архив курсов валют: API + PostgreSQL в Docker Compose

Тема проекта: сервис хранения и просмотра истории курсов валют.
API написан на Java 17 (Spring Boot), данные лежат в PostgreSQL 16.

## Сущность

`CurrencyRate`: курс валюты к рублю на дату.

| Поле | Тип | Пример |
|------|-----|--------|
| id | Long | 1 |
| currency | String(3) | USD |
| rate | decimal(18,4) | 92.5000 |
| rateDate | date | 2026-01-15 |

## Эндпоинты

| Метод | URL | Что делает |
|-------|-----|------------|
| GET | /health | проверка сервиса |
| GET | /currencies | коды валют, которые есть в архиве |
| GET | /rates | все записи, `?currency=USD` для истории одной валюты |
| GET | /rates/{id} | одна запись |
| POST | /rates | создать |
| PUT | /rates/{id} | изменить |
| DELETE | /rates/{id} | удалить |

## Сервисы

- `db`: образ postgres:16, база `app`, volume `db_data`, healthcheck `pg_isready`.
- `api`: собирается из Dockerfile, порт 8080, ходит в базу по имени `db`.

Оба сервиса в сети `appnet`. Настройки подключения передаются через `environment`.
`api` стартует только после того, как база прошла healthcheck.

## Запуск

```bash
docker compose up --build -d
docker compose ps
docker compose logs
```

## Проверка CRUD

```bash
curl -X POST http://localhost:8080/rates -H "Content-Type: application/json" -d '{"currency":"USD","rate":92.5,"rateDate":"2026-01-15"}'
curl -X POST http://localhost:8080/rates -H "Content-Type: application/json" -d '{"currency":"EUR","rate":100.2,"rateDate":"2026-01-15"}'
curl http://localhost:8080/rates
curl http://localhost:8080/rates/1
curl "http://localhost:8080/rates?currency=USD"
curl -X PUT http://localhost:8080/rates/1 -H "Content-Type: application/json" -d '{"currency":"USD","rate":93.1,"rateDate":"2026-01-16"}'
curl -i -X DELETE http://localhost:8080/rates/2
```

## Сохранение данных

```bash
docker compose down
docker compose up -d
curl http://localhost:8080/rates
docker compose exec db psql -U postgres -d app -c "select * from currency_rates;"
```

`down` удаляет контейнеры, но не volume. Полная очистка вместе с данными: `docker compose down -v`.

## Подтверждения

- [docs/compose-ps.txt](docs/compose-ps.txt)
- [docs/crud-check.txt](docs/crud-check.txt)
- [docs/persistence-check.txt](docs/persistence-check.txt)
- [docs/compose-logs.txt](docs/compose-logs.txt)
