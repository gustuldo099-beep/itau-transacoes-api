# itau-transacoes-api

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?style=flat-square&logo=springboot)
![Maven](https://img.shields.io/badge/Maven-3.9-blue?style=flat-square&logo=apachemaven)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?style=flat-square&logo=docker)
![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)

REST API for receiving financial transactions and returning real-time statistics. Built as a solution to the **Itaú Unibanco Programming Challenge**.

---

## Features

- Accepts and validates financial transactions via REST
- Computes real-time statistics (count, sum, avg, min, max) over a configurable sliding time window
- 100% in-memory storage — no database required
- Thread-safe concurrent access via `CopyOnWriteArrayList`
- Interactive API documentation with Swagger UI
- Health monitoring via Spring Actuator
- Fully containerized with Docker multi-stage build
- Automated tests covering both happy paths and edge cases

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2.5 |
| Build | Maven |
| Validation | Jakarta Bean Validation |
| Documentation | SpringDoc OpenAPI 3 / Swagger UI |
| Observability | Spring Boot Actuator |
| Tests | JUnit 5 + Mockito + MockMvc |
| Container | Docker (multi-stage build) |

---

## API Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `POST` | `/transacao` | Submit a new transaction | `201 Created` |
| `DELETE` | `/transacao` | Clear all stored transactions | `200 OK` |
| `GET` | `/estatistica` | Get statistics for the last 60s | `200 OK` |
| `GET` | `/actuator/health` | Application health check | `200 OK` |

### POST /transacao

**Request body:**
```json
{
  "valor": 123.45,
  "dataHora": "2024-08-07T12:34:56.789-03:00"
}
```

**Validation rules:**
- `valor` — required, must be ≥ 0
- `dataHora` — required, ISO 8601 format, must not be in the future

**Responses:**
- `201` — transaction accepted
- `422` — rejected (business rule violation)
- `400` — malformed JSON or invalid field types

### GET /estatistica

**Response:**
```json
{
  "count": 10,
  "sum": 1234.56,
  "avg": 123.456,
  "min": 12.34,
  "max": 123.56
}
```

> When there are no transactions in the time window, all fields return `0`.

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `./mvnw` wrapper)
- Docker (optional)

### Run locally

```bash
# Clone the repository
git clone https://github.com/<your-username>/itau-transacoes-api.git
cd itau-transacoes-api

# Run with Maven wrapper
./mvnw spring-boot:run
```

### Run with Docker

```bash
docker build -t itau-transacoes-api .
docker run -p 8080:8080 itau-transacoes-api
```

### Run with Docker Compose

```bash
docker-compose up --build
```

### Run tests

```bash
./mvnw test
```

---

## Configuration

The statistics time window is configurable without recompiling:

```properties
# application.properties (default: 60 seconds)
transacoes.janela-segundos=60
```

Or via environment variable:

```bash
TRANSACOES_JANELA_SEGUNDOS=120
```

---

## URLs

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interactive API documentation |
| `http://localhost:8080/actuator/health` | Health check endpoint |
| `http://localhost:8080/api-docs` | OpenAPI 3 contract (JSON) |

---

## Architecture

The project follows a layered architecture where each layer has a single, well-defined responsibility:

```
Controller  →  Service  →  Repository  →  In-memory store
   HTTP          Business      Data
  boundary        logic       access
```

**Key design decisions:**

- `CopyOnWriteArrayList` for thread-safe in-memory storage — lock-free reads dominate the access pattern
- `DoubleSummaryStatistics` (Java 8+) to compute all five statistics in a single O(n) stream pass
- Sliding time window recalculated on every request — no timers or scheduling needed
- `BigDecimal` for all monetary values to avoid floating-point precision errors
- `OffsetDateTime` to correctly handle ISO 8601 timestamps with timezone offsets
- Validation split across two layers: Bean Validation handles structural constraints (`@NotNull`, `@DecimalMin`), while the Service handles business rules (future timestamps)

---

## License

This project is licensed under the MIT License.