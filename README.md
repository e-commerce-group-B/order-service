# Order Service

Microservice that handles order creation and orchestrates communication with the Product Service (REST) and Notification Service (RabbitMQ).

### API
Swagger UI: `http://localhost:8082/swagger-ui.html`

### Flow
1. Call Product Service (`GET /products/{id}`) to fetch product details.
2. Calculate total price (`unitPrice × quantity`).
3. Persist the order in `order_db`.
4. Publish an `OrderEvent` to RabbitMQ for the Notification Service.

Running
```
docker compose up -d order-db rabbitmq
mvn spring-boot:run
```

Testing
```
mvn test
```

CI/CD
1. Run unit tests.
2. Build with Maven.
3. Run SonarCloud static analysis.
