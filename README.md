# Dealership Service

Микросервисное приложение мультибрендового автосалона. Два независимых сервиса общаются через **gRPC** и **Kafka**, каждый со своей БД **Postgres**, аутентификация через **Keycloak**.

---

## Архитектура

Система состоит из двух микросервисов:

| Сервис | Описание |
|---|---|
| **order-service** | Управление заказами, клиентами, менеджерами |
| **storage-service** | Склад автомобилей и запчастей, резервирование |

```mermaid
graph TB
    Client([Клиент / Менеджер / Администратор])
    KC[Keycloak]

    subgraph order-service [order-service]
        OS[Spring Boot App]
        ODB[(PostgreSQL\norders_db)]
        OS --> ODB
    end

    subgraph storage-service [storage-service]
        SS[Spring Boot App]
        SDB[(PostgreSQL\nstorage_db)]
        SS --> SDB
    end

    KF[Apache Kafka]

    Client -->|JWT Bearer| OS
    Client -->|JWT Bearer| SS
    OS & SS -->|token validation| KC

    OS -->|gRPC GetCars| SS
    OS <-->|events| KF
    SS <-->|events| KF
```

---

## Технологический стек

### Core

| Технология | Применение |
|---|---|
| **Java 21** | Язык разработки |
| **Spring Boot** | Основной фреймворк обоих сервисов |
| **Gradle** | Мультимодульная сборка (`settings.gradle` + субпроекты) |

### Базы данных и миграции

| Технология | Применение |
|---|---|
| **PostgreSQL 16** | База данных |
| **Spring Data JPA / Hibernate** | ORM, репозитории |
| **Liquibase** | Версионные миграции схемы БД |

### Межсервисное взаимодействие

| Технология | Применение |
|---|---|
| **Apache Kafka 3.7** | Асинхронный обмен событиями (заказы, подтверждения, отмены) |
| **gRPC + Protobuf** | Синхронные запросы данных об автомобилях из `order-service` в `storage-service` |
| **Outbox Pattern** | Гарантированная доставка событий: событие сначала пишется в БД, затем публикуется в Kafka |

### Безопасность

| Технология | Применение |
|---|---|
| **Keycloak 26** | Identity Provider, управление пользователями и ролями |
| **Spring Security + OAuth2 Resource Server** | Валидация JWT-токенов в каждом сервисе |

### API и документация

| Технология | Применение |
|---|---|
| **Spring Web MVC** | REST API |
| **SpringDoc OpenAPI 2 / Swagger UI** | Автогенерация документации, доступна по `/swagger-ui.html` |

### Тестирование

| Технология | Применение |
|---|---|
| **JUnit 5 + Mockito** | Unit-тесты |
| **Testcontainers** | Интеграционные тесты |

### Инфраструктура

| Технология | Применение |
|---|---|
| **Docker** | Контейнеризация каждого сервиса |
| **Docker Compose** | Локальный оркестратор: PostgreSQL × 2, Kafka, Keycloak, оба сервиса |

---

## Взаимодействие микросервисов

### gRPC: запрос данных об автомобилях

`order-service` выступает gRPC-клиентом, `storage-service` — сервером. Используется для синхронного получения данных об автомобилях при формировании заказа.

```protobuf
service CarGrpcService {
  rpc GetAllCars(GetAllCarsRequest)       returns (GetAllCarsResponse);
  rpc GetCarById(GetCarByIdRequest)       returns (GetCarByIdResponse);
  rpc GetCarsByIds(GetCarsByIdsRequest)   returns (GetCarsByIdsResponse);
}
```

### Kafka: асинхронные события заказов

Сервисы общаются через события — ни один не знает об API другого, только о контракте события.

```mermaid
sequenceDiagram
    participant C as Клиент
    participant OS as order-service
    participant KF as Kafka
    participant SS as storage-service

    C->>OS: POST /orders/available (купить авто в наличии)
    OS->>KF: available-car-order-sent-for-approval
    KF->>SS: available-car-order-sent-for-approval
    SS->>SS: Проверить авто, зарезервировать
    SS->>KF: order-approved / order-rejected
    KF->>OS: order-approved / order-rejected
    OS->>OS: Перевести заказ в READY_FOR_ISSUING / CANCELLED
```

```mermaid
sequenceDiagram
    participant C as Клиент
    participant OS as order-service
    participant KF as Kafka
    participant SS as storage-service

    C->>OS: POST /orders/custom (заказ с комплектацией)
    OS->>KF: sent-for-nodes-checking
    KF->>SS: sent-for-nodes-checking
    SS->>SS: Проверить наличие узлов
    SS->>KF: nodes-in-storage / nodes-not-in-storage
    KF->>OS: nodes-in-storage / nodes-not-in-storage
    OS->>OS: approve() / cancel()

    Note over OS,SS: При оплате — повторная резервация узлов
    OS->>KF: custom-car-order-sent-for-approval
    KF->>SS: custom-car-order-sent-for-approval
    SS->>KF: order-approved / order-rejected
    KF->>OS: Перевести заказ в READY_FOR_ISSUING
```

---

## Доменная модель

### Роли

| Роль | Возможности |
|---|---|
| **Клиент** | Просмотр и фильтрация авто, заказы, тест-драйв |
| **Менеджер автосалона** | Работа с заказами, управление списком авто для тест-драйвов |
| **Администратор склада** | CRUD автомобилей и запчастей |
| **Системный администратор** | Полный доступ ко всем сущностям |

### Типы заказов

**Заказ на авто в наличии** — клиент выбирает конкретный авто со склада:

![Статусная машина](imgs/common_order.png)

**Заказ с кастомной комплектацией** — клиент собирает авто из узлов (колёса, двигатель, КПП, кузов, руль, интерьер). Каждый узел совместим с конкретными моделями. Итоговая цена = базовая цена модели + доплаты за выбранные варианты:

![Статусная машина](imgs/custom_order.png)

**Заявка на тест-драйв** — бронирование даты и времени тест-драйва конкретного авто.

### Use Case

<details>
  <summary>Use Case диаграмма</summary>

![Use Case](imgs/use_case.png)

</details>

---

## Быстрый старт

### Требования
- Docker + Docker Compose

### Запуск

```bash
cp .env.example .env

docker compose up --build
```

После запуска доступно:

| Сервис | URL |
|---|---|
| order-service Swagger UI | http://localhost:8082/swagger-ui.html |
| storage-service Swagger UI | http://localhost:8081/swagger-ui.html |
| Keycloak Admin Console | http://localhost:8080 |


