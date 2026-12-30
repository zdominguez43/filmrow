# FilmRow

A movie ticketing platform with movie and seat selection, built with Java and Spring Boot.

**Status:** In progress.

## The problem 

When two people book the same seat at the same time, only one person should get it. Without proper concurrency control, both users could potentially book the same seat resulting in double booking.

**Planned Approach:** Use a database unique constraint as a line of defense, in addition to locking and seat holds that expire, validated with testing

## Goals

- [ ] REST API for movies, screenings, and seats
- [ ] Seat booking with no double-booking, proven by a multi-threaded test
- [ ] Seat holds that expire after a few minutes
- [ ] Login with JWT and customer/admin roles
- [ ] React frontend with a seat map
- [ ] CI pipeline and a live deployment

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Data JPA
- **Database:** PostgreSQL (w/ Docker Compose)
- **Testing:** JUnit 5, Mockito
- **Planned:** Flyway, Spring Security, Redis, React, GitHub Actions

## Database Design

![ER diagram](docs/filmrow_entity_diagram.png)

Seats are permanently assigned to an auditorium, but their availability is determined by the `Screening_Seat` table, where a seat can be booked for one screening but still be available for another. 

## Getting Started

1. Copy `.env.example` to `.env` and set a password
2. Start the db: `docker compose up -d`
3. Load your variables (Git Bash): `set -a; source .env; set +a`
4. Run the app: `./mvnw spring-boot:run`

## Tests

Run movie service unit tests:
`./mvnw test -Dtest=MovieServiceTest`

Run movie controller tests:
`./mvnw test -Dtest=MovieControllerTest`

Run all tests
`./mvnw test` 