
# Concurrent Seat Reservation API

A backend REST API for managing event seat reservations with
transactional consistency, concurrency control, and idempotent
booking operations.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- Flyway
- Redis
- Maven

## Core Features

- View available seats
- Temporary seat holds
- Idempotent booking confirmation
- Booking cancellation
- Hold expiration
- Waitlist management
- Concurrent reservation protection

## Architecture

Modular monolith using Spring Boot.

PostgreSQL is the primary source of truth.
Redis will be introduced only for justified use cases.

## Running Locally

Setup instructions will be added as the project develops.

## Testing

JUnit 5 and Testcontainers will be used for
integration and concurrency testing.

## Project Status

Under development.
