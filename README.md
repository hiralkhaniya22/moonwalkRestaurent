# MoonWalk Kitchen

A Spring Boot backend service for calculating real-time kitchen order preparation estimates and countdown timers. Designed to support multiple restaurants, each with its own kitchen stations, menu recipes, and scheduling strategy.

## Tech Stack

- **Java 21**
- **Spring Boot 3.3.5** (Web, Data JPA, Validation)
- **PostgreSQL** (HikariCP connection pooling)
- **Lombok**
- **H2 & JUnit 5** (for testing)

## Features

- **Multi-restaurant support:** Restaurants, stations, dishes, and recipes are stored in the database and configured via REST API.
- **Station-aware scheduling:** Models parallel kitchen capacity (e.g., 2 grill slots, 1 fryer slot) and multi-step dish preparation.
- **Pluggable estimation strategies:**
  - `STATION_AWARE` *(default)* — Simulates earlier active orders across kitchen stations in arrival order with gap-filling.
  - `FIFO` — Estimates wait time from total queued work divided by total station capacity, bounded by the order's longest dish.
  - `SHORTEST_JOB_FIRST` — Prioritizes smaller orders while applying wait-time aging so larger orders do not starve.
- **Concurrency safety:** Uses per-restaurant pessimistic row locking (`SELECT ... FOR UPDATE`) when placing orders to prevent stale queue reads.
- **Estimation audit logging:** Records every estimate (`estimated_seconds`, `queue_length`, `algorithm`) and updates `elapsed_seconds` when an order completes or is cancelled.
- **Fallback handling:** If a strategy throws an error, the service falls back to the restaurant's `defaultPrepSeconds` and logs the estimate under `FALLBACK`.
- **Built-in demo UI:** Served at `http://localhost:8080/` with a seeded `"MoonWalk"` restaurant on startup (`moonwalk.seed-demo=true`).

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL

> **Note:** If your IDE reports missing getters/constructors, ensure the Lombok plugin is installed and annotation processing is enabled.

### Database Setup

Create the PostgreSQL database:

```sql
CREATE DATABASE moonwalk;
```

Update `src/main/resources/application.properties` if your PostgreSQL credentials differ from the defaults (`postgres` / `postgres`).

### Run the Application

```bash
mvn spring-boot:run
```

Once started, open [http://localhost:8080/](http://localhost:8080/) to view the demo UI. Schema tables and the initial `"MoonWalk"` demo restaurant are created automatically.

## API Endpoints

### Restaurants & Strategies

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/restaurants` | Onboard a new restaurant with stations and menu dishes |
| `GET` | `/api/restaurants` | List all restaurants |
| `GET` | `/api/restaurants/{id}` | Get restaurant details, stations, and menu |
| `POST` | `/api/restaurants/{id}/dishes` | Add a new dish to an existing restaurant |
| `PATCH` | `/api/restaurants/{id}/strategy` | Update a restaurant's estimation strategy |
| `GET` | `/api/strategies` | List available estimation strategies |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/restaurants/{restaurantId}/orders` | Place an order and get its estimated ready time |
| `GET` | `/api/restaurants/{restaurantId}/orders` | List all orders for a restaurant (newest first) |
| `GET` | `/api/orders/{orderId}` | Get current order details and remaining countdown seconds |
| `PATCH` | `/api/orders/{orderId}/status` | Update order status (`PREPARING`, `READY`, `CANCELLED`) |
| `GET` | `/api/orders/{orderId}/estimations` | Get estimation audit logs for an order |

### Example Request

Place an order:

```bash
curl -X POST http://localhost:8080/api/restaurants/1/orders \
  -H "Content-Type: application/json" \
  -d '{"items":[{"dishId":1,"quantity":2}]}'
```

## Project Structure

```text
src/main/java/com/moonwalk/kitchen/
├── api/          # REST controllers and global exception handler
├── config/       # Application configuration and demo data loader
├── domain/       # JPA entities (Restaurant, Station, Dish, CustomerOrder, EstimationLog)
├── dto/          # Request and response payloads
├── exception/    # Custom HTTP-mapped exceptions
├── repository/   # Spring Data JPA repositories
├── service/      # Business logic interfaces and implementations
└── strategy/     # Estimation strategies, KitchenSimulator, and StrategyRegistry
```

## Configuration

Key settings in `src/main/resources/application.properties`:

- `spring.datasource.hikari.maximum-pool-size=10` — Bounded HikariCP pool size.
- `spring.jpa.open-in-view=false` — Prevents holding database connections open during HTTP rendering.
- `spring.transaction.default-timeout=15s` — Caps transaction wait time.
- `moonwalk.seed-demo=true` — Seeds the demo restaurant on first startup.
