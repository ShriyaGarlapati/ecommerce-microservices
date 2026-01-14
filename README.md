# Distributed E‑commerce Microservices Platform

A personal e‑commerce backend built with Java 21, Spring Boot 3, PostgreSQL, Kafka, and a microservices architecture (users, products, orders, inventory, payments, notifications).
## Architecture

- Spring Boot microservices: user, product, order, inventory, payment, notification (+ Eureka, API Gateway, Config Server). 
- REST for synchronous calls, Kafka for asynchronous order and inventory workflows.

## Tech Stack

- Java 21, Spring Boot 3, Spring Web, Spring Data JPA, Spring Cloud (Eureka, Gateway), Spring Boot Actuator.
- PostgreSQL with one `ecommerce` database and one schema per microservice (e.g., `user_service`, `product_service`, `order_service`, `inventory_service`, `payment_service`, `notification_service`). 
- Apache Kafka for order, inventory, and payment events.

## Running Locally

- Start infrastructure (Postgres, Kafka, etc.) with Docker Compose.
- Build services: `mvn clean package` from project root.
- Run Eureka, API Gateway, then each microservice with `mvn spring-boot:run`.

## APIs (Examples)

- Product: `GET /api/products`, `POST /api/products` (catalog with JSONB attributes and images).
- Orders: `POST /api/orders`, `GET /api/orders/{id}` (triggers Kafka order events).
- Inventory: `GET /api/inventory?sku=<sku>` (stock checks).
