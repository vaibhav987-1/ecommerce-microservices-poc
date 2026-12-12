# E-commerce Microservices POC

Java 17, Spring Boot 3.4.5, Maven, Spring Data JPA, H2 in-memory databases and OpenFeign.

| Service | Port | Isolated H2 database |
|---|---:|---|
| Order Service | 8080 | `order_db` |
| Inventory Service | 8081 | `inventory_db` |
| Payment Service | 8082 | `payment_db` |

Order Service coordinates a basic Saga-style workflow: create a PENDING order, reserve inventory, process payment, then confirm the order. If payment fails after stock reservation, it asks Inventory Service to release the reservation and marks the order FAILED. Each service has its own local database transaction; this is not a distributed ACID transaction.

## Requirements
- JDK 17
- Maven 3.8+
- No Docker or external database required

## Run
Build from the project root:
```bash
mvn clean package
```
Start each service in a separate terminal, in this order:
```bash
mvn -f inventory-service/pom.xml spring-boot:run
```
```bash
mvn -f payment-service/pom.xml spring-boot:run
```
```bash
mvn -f order-service/pom.xml spring-boot:run
```

Each service starts its own in-memory H2 database. Data is lost when that service stops. Hibernate creates the tables at startup (`ddl-auto: create-drop`).

## H2 console
Open the relevant console:
- Order: `http://localhost:8080/h2-console` — JDBC URL `jdbc:h2:mem:order_db`
- Inventory: `http://localhost:8081/h2-console` — JDBC URL `jdbc:h2:mem:inventory_db`
- Payment: `http://localhost:8082/h2-console` — JDBC URL `jdbc:h2:mem:payment_db`

For all three: user `sa`, blank password, driver `org.h2.Driver`.

## Initialize inventory
```bash
curl -X POST http://localhost:8081/inventory -H "Content-Type: application/json" -d "{\"productId\":1001,\"availableQuantity\":20}"
```

## Successful order
```bash
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d "{\"productId\":1001,\"quantity\":2,\"amount\":1499.00}"
```

## Simulate payment failure / compensation
```bash
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d "{\"productId\":1001,\"quantity\":3,\"amount\":999.00,\"simulatePaymentFailure\":true}"
```
Expected: order FAILED and reserved inventory released. This flag is only a demonstration switch.

## Order tables
Order Service has an `orders` table and an `order_items` table with a one-to-many relationship. JPA cascade persists the line item with its order. The current request creates one line item from the productId/quantity/amount fields; the model is ready to extend to multiple items.

## APIs
- Order: `POST /orders`, `GET /orders/{id}`
- Inventory: `POST /inventory`, `GET /inventory/{productId}`, `POST /inventory/reserve`, `POST /inventory/release/{orderId}`
- Payment: `POST /payments/process`, `POST /payments/refund/{orderId}`, `GET /payments/order/{orderId}`
- All services: `/actuator/health`

## Notes
- H2 is in-memory: each service has a separate database and data is not durable across restarts.
- Payment is simulated; no real payment gateway is called. Never store real card details.
- For production, add durable Saga state, idempotency, retries/timeouts, transactional outbox/inbox, authentication, secrets, observability and schema migrations.
- Redis, Kafka, Circuit Breaker, API Gateway, JWT and Kubernetes are not included in this baseline.
