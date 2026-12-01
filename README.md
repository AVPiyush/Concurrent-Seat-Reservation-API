# Concurrent Seat & Ticket Reservation API

A backend REST API for event ticket reservations, designed to handle concurrent booking requests safely and prevent double-booking of seats.

Built with **Java 21, Spring Boot, PostgreSQL, Spring Data JPA, and Flyway**. The project focuses on transaction management, database-level concurrency control, idempotent requests, and integration testing.

## Key Features

- **Event seat listing** — retrieve seats and their current availability.
- **Temporary seat holds** — reserve a seat temporarily for five minutes.
- **Concurrent booking protection** — serialize competing requests using PostgreSQL pessimistic row-level locking.
- **Idempotent hold creation** — safely handle retries using client-provided idempotency keys.
- **Booking confirmation** — convert an active hold into a confirmed booking.
- **Hold cancellation and expiry** — release seats when customers cancel or holds expire.
- **Booking cancellation** — cancel confirmed bookings and make seats available again.
- **Waitlist management** — join, view, and leave a waitlist for occupied seats.
- **Database migrations** — manage schema changes and sample data with Flyway.
- **API documentation** — explore endpoints using Swagger UI.
- **Integration and concurrency tests** — verify database behavior using JUnit 5 and Testcontainers.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2 | Application framework |
| Spring Web | REST API |
| Spring Data JPA / Hibernate | Persistence and ORM |
| PostgreSQL 16 | Relational database |
| Flyway | Database migrations |
| Bean Validation | Request validation |
| JUnit 5 | Automated testing |
| Testcontainers | PostgreSQL integration tests |
| Docker Compose | Local infrastructure |
| Swagger / OpenAPI | API documentation |
| Maven Wrapper | Build and dependency management |

## Architecture

The project uses a simple layered monolithic architecture.

```text
Client
  |
  v
REST Controllers
  |
  v
Service Layer
  |
  v
Spring Data JPA Repositories
  |
  v
PostgreSQL
```

### Main responsibilities

- **Controllers:** expose REST endpoints and validate incoming requests.
- **Services:** implement reservation rules and transaction boundaries.
- **Repositories:** access the database and acquire pessimistic locks.
- **Entities:** represent events, seats, holds, bookings, idempotency records, and waitlist entries.
- **Flyway:** creates and evolves the database schema.

## Concurrency and Double-Booking Prevention

Preventing two customers from reserving the same seat is the central engineering problem addressed by this project.

When a customer requests a hold:

1. The application registers the idempotency key.
2. It obtains a PostgreSQL pessimistic write lock on the requested seat.
3. It checks the seat's active status, event sales window, existing bookings, and active holds.
4. It creates a five-minute hold if the seat is available.
5. It commits the hold and its associated idempotency record in one transaction.

Other requests competing for the same seat must wait for the seat lock. Once the first transaction commits, subsequent requests recheck availability and cannot create another active hold.

The database also enforces partial unique indexes for active holds and confirmed bookings, providing an additional integrity safeguard.

### Idempotency

Hold creation requires an `Idempotency-Key` header.

The key is scoped to the customer and operation. The request payload is hashed so that:

- Retrying the same request returns the original hold.
- Reusing the same key with a different request returns a conflict.
- Concurrent requests using the same key resolve to one logical hold.

PostgreSQL's unique constraint and `INSERT ... ON CONFLICT DO NOTHING` support this behavior.

## Database Design

The application uses six main tables:

| Table | Responsibility |
|---|---|
| `events` | Event information and sales windows |
| `seats` | Seats belonging to events |
| `holds` | Temporary seat reservations |
| `bookings` | Confirmed and cancelled bookings |
| `idempotency_records` | Idempotency keys and original request results |
| `waitlist_entries` | Customer waitlist registrations |

Flyway migrations create the schema and insert sample event and seat data.

## Getting Started

### Prerequisites

Install the following:

- Java 21
- Docker Desktop
- Git

Maven does not need to be installed globally; the repository includes the Maven Wrapper.

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/concurrent-seat-reservation-api.git
cd concurrent-seat-reservation-api
```

Replace `YOUR_USERNAME` with your GitHub username.

### 2. Configure environment variables

Copy the example environment file:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Edit `.env` and configure your local PostgreSQL credentials:

```env
POSTGRES_DB=reservation_db
POSTGRES_USER=reservation_user
POSTGRES_PASSWORD=change_this_local_password
```

Do not commit `.env`. It is excluded through `.gitignore`.

### 3. Start PostgreSQL and Redis

```powershell
docker compose up -d
```

Check container status:

```powershell
docker compose ps
```

PostgreSQL is the source of truth for reservation state. Redis is included in the local infrastructure but is not used for seat locking or booking consistency in the current implementation.

### 4. Load environment variables into PowerShell

Spring Boot does not automatically load the root `.env` file. Load its values into the current terminal session:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)=(.*)$') {
        Set-Item -Path "Env:$($matches[1].Trim())" -Value $matches[2].Trim()
    }
}
```

### 5. Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway applies the database migrations during application startup.

The API runs at:

```text
http://localhost:8080
```

### 6. Open API documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## API Endpoints

Base URL: `/api/v1`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/events/{eventId}/seats` | List event seats and availability |
| POST | `/seats/{seatId}/holds` | Create a temporary hold |
| POST | `/holds/{holdId}/confirm?customerEmail={email}` | Confirm a hold |
| POST | `/holds/{holdId}/cancel?customerEmail={email}` | Cancel an active hold |
| POST | `/bookings/{bookingId}/cancel?customerEmail={email}` | Cancel a confirmed booking |
| POST | `/seats/{seatId}/waitlist` | Join a seat's waitlist |
| GET | `/seats/{seatId}/waitlist` | View the waitlist |
| DELETE | `/seats/{seatId}/waitlist/{entryId}?customerEmail={email}` | Leave the waitlist |

### Example: Create a hold

Request:

```http
POST /api/v1/seats/1/holds
Content-Type: application/json
Idempotency-Key: customer-hold-001
```

Body:

```json
{
  "customerEmail": "customer@example.com"
}
```

A successful request returns `201 Created` with the hold ID, seat details, status, and expiry time.

### Example: Confirm a hold

```http
POST /api/v1/holds/{holdId}/confirm?customerEmail=customer@example.com
```

A successful confirmation creates a booking and changes the hold status to `CONFIRMED`.

See Swagger UI for complete request and response schemas.

## Running Tests

Run the full verification:

```powershell
.\mvnw.cmd clean verify
```

The integration tests use Testcontainers to run against PostgreSQL rather than relying only on an in-memory database.

The concurrency tests cover:

- 100 concurrent requests competing for one seat: exactly one successful hold.
- 10 concurrent requests using the same idempotency key: all receive the same hold ID.

Docker Desktop must be running for Testcontainers-based tests.

## Current Scope and Limitations

This repository focuses on the core reservation and booking engine.

The following are intentionally outside the current implementation:

- User authentication and authorization.
- Payment processing and payment webhooks.
- Automatic waitlist promotion and notification delivery.
- RabbitMQ or other message brokers.
- Microservice decomposition.
- AI-powered features.
- Production cloud deployment and observability setup.
- Frontend application.

Customer email parameters currently identify the owner of a reservation; they are not a substitute for authentication.

## Engineering Decisions

Some deliberate design choices:

- **PostgreSQL row locking:** seat-level pessimistic locks serialize competing reservation operations.
- **Database constraints:** partial unique indexes provide an additional layer of protection against duplicate active holds and confirmed bookings.
- **Idempotency:** retries do not create duplicate logical holds.
- **Transactional operations:** related reservation changes are committed together.
- **Testcontainers:** integration tests exercise real PostgreSQL behavior.
- **Simple layered architecture:** the project avoids unnecessary microservices and abstractions.

## Future Improvements

Potential next steps include:

- React frontend for event browsing and seat selection.
- Authentication and customer accounts.
- Payment integration with reliable webhook handling.
- Transactional outbox and message-driven workflows.
- Automatic waitlist promotion.
- CI/CD pipeline and cloud deployment.
- Metrics, monitoring, and load testing.

## License

This project is available under the MIT License. Add a `LICENSE` file to the repository if you choose to distribute it under that license.
