# Hexagonal Architecture Demo

A portfolio project demonstrating **Hexagonal Architecture** (also known as Ports & Adapters) using Java 21 and Spring Boot 3.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    INFRASTRUCTURE                           │
│                                                             │
│   ┌─────────────┐         ┌──────────────────────────────┐ │
│   │ REST        │         │ JPA Persistence Adapter      │ │
│   │ Controller  │         │ Log Notification Adapter     │ │
│   │ (input      │         │ (output adapters /           │ │
│   │  adapter)   │         │  driven adapters)            │ │
│   └──────┬──────┘         └──────────────┬───────────────┘ │
│          │                               │                  │
│   ───────┼──── APPLICATION BOUNDARY ─────┼──────────────── │
│          │                               │                  │
│          ▼                               ▼                  │
│   ┌─────────────────────────────────────────────────────┐  │
│   │                  APPLICATION                        │  │
│   │                                                     │  │
│   │  Input Ports          Output Ports                  │  │
│   │  ┌───────────────┐    ┌───────────────────────┐     │  │
│   │  │ CreateOrder   │    │ OrderRepositoryPort   │     │  │
│   │  │ GetOrder      │    │ NotificationPort      │     │  │
│   │  │ ListOrders    │    └───────────────────────┘     │  │
│   │  │ UpdateStatus  │                                  │  │
│   │  └───────────────┘                                  │  │
│   │                                                     │  │
│   │                  OrderService                       │  │
│   └─────────────────────────────────────────────────────┘  │
│                          │                                  │
│   ───────────────── DOMAIN BOUNDARY ──────────────────────  │
│                          │                                  │
│                          ▼                                  │
│   ┌─────────────────────────────────────────────────────┐  │
│   │                    DOMAIN                           │  │
│   │                                                     │  │
│   │   Order (Aggregate Root)   Money (Value Object)     │  │
│   │   OrderItem (Value Object) OrderStatus (Enum)       │  │
│   │                                                     │  │
│   │   Pure Java — zero framework dependencies           │  │
│   └─────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## Key Concepts Demonstrated

| Concept | Where |
|---|---|
| **Aggregate Root** | `Order.java` — encapsulates business rules (state transitions) |
| **Value Object** | `Money.java`, `OrderItem.java` — immutable, no identity |
| **Input Port** | `CreateOrderUseCase`, `GetOrderUseCase`, etc. — define *what* the app can do |
| **Output Port** | `OrderRepositoryPort`, `NotificationPort` — define *what* the app needs |
| **Input Adapter** | `OrderRestController` — translates HTTP → use case calls |
| **Output Adapter** | `OrderPersistenceAdapter`, `LogNotificationAdapter` — implement output ports |
| **Wiring** | `BeanConfiguration` — the only place that knows all adapters |

## Project Structure

```
src/main/java/com/example/hexagonal/
├── domain/
│   ├── model/
│   │   ├── Order.java              # Aggregate root
│   │   ├── OrderItem.java          # Value object
│   │   ├── Money.java              # Value object
│   │   └── OrderStatus.java        # Enum
│   └── exception/
│       └── OrderNotFoundException.java
├── application/
│   ├── port/
│   │   ├── input/                  # Driving ports (what the app exposes)
│   │   │   ├── CreateOrderUseCase.java
│   │   │   ├── GetOrderUseCase.java
│   │   │   ├── ListOrdersUseCase.java
│   │   │   └── UpdateOrderStatusUseCase.java
│   │   └── output/                 # Driven ports (what the app needs)
│   │       ├── OrderRepositoryPort.java
│   │       └── NotificationPort.java
│   └── service/
│       └── OrderService.java       # Implements all input ports
└── infrastructure/
    ├── adapter/
    │   ├── input/rest/             # HTTP adapter (driving)
    │   │   ├── OrderRestController.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── dto/
    │   └── output/
    │       ├── persistence/        # JPA adapter (driven)
    │       └── notification/       # Log adapter (driven)
    └── config/
        └── BeanConfiguration.java  # Wires everything together
```

## Running the Project

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`. It uses an **H2 in-memory database** — no setup needed.

H2 console available at: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:ordersdb`)

## API Examples

**Create an order:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "items": [
      {
        "productId": "prod-001",
        "productName": "Laptop",
        "quantity": 1,
        "unitPrice": 999.99,
        "currency": "USD"
      }
    ]
  }'
```

**Get an order:**
```bash
curl http://localhost:8080/api/orders/{orderId}
```

**List orders by customer:**
```bash
curl http://localhost:8080/api/orders?customerId=customer-123
```

**Update order status:**
```bash
curl -X PATCH http://localhost:8080/api/orders/{orderId}/status \
  -H "Content-Type: application/json" \
  -d '{"status": "CONFIRMED"}'
```

**Valid status transitions:** `PENDING → CONFIRMED → SHIPPED → DELIVERED` or any non-shipped/delivered → `CANCELLED`

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Data JPA + H2
- Lombok
- Maven
