# Order Service

Microservice that handles order creation and orchestrates communication with the Product Service (REST) and Notification Service (RabbitMQ).

## API

| Method | Endpoint    | Description     |
| ------ | ----------- | --------------- |
| POST   | `/orders` | Create an order |

Swagger UI: `http://localhost:8082/swagger-ui.html`

## Order creation workflow

1. Call Product Service (`GET /products/{id}`) to fetch product details.
2. Calculate total price (`unitPrice × quantity`).
3. Persist the order in `order_db`.
4. Publish an `OrderEvent` to RabbitMQ for the Notification Service.

## Configuration (environment variables)

| Variable                | Default                                       | Description              |
| ----------------------- | --------------------------------------------- | ------------------------ |
| `SERVER_PORT`         | `8082`                                      | HTTP port                |
| `DB_URL`              | `jdbc:postgresql://localhost:5432/order_db` | JDBC URL                 |
| `DB_USERNAME`         | `postgres`                                  | DB user                  |
| `DB_PASSWORD`         | `postgres`                                  | DB password              |
| `PRODUCT_SERVICE_URL` | `http://localhost:8081`                     | Product Service base URL |
| `RABBITMQ_HOST`       | `localhost`                                 | RabbitMQ host            |
| `RABBITMQ_PORT`       | `5672`                                      | RabbitMQ port            |
| `RABBITMQ_USERNAME`   | `guest`                                     | RabbitMQ user            |
| `RABBITMQ_PASSWORD`   | `guest`                                     | RabbitMQ password        |

## Running locally

```
docker compose up -d order-db rabbitmq
mvn spring-boot:run
```

## Testing

```
mvn test
```

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`) runs on every pull request to `main`:

1. Run unit tests.
2. Build with Maven.
3. Run SonarCloud static analysis.

The pipeline fails if any test or build step fails. Required repository secret: `SONAR_TOKEN`.

## Architecture

- **Controller** (`OrderController`)
- **Service** (`OrderService` + `OrderServiceImpl`)
- **Client** (`ProductClient`) — REST call to Product Service
- **Publisher** (`OrderEventPublisher`) — RabbitMQ producer
- **Repository** (`OrderRepository`)
- **Config** (`RabbitMQConfig`, `RestClientConfig`, `OpenApiConfig`)
