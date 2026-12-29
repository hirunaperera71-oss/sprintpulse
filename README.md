# SprintPulse — Phase 0 foundation

SprintPulse is a learning-focused, recruiter-ready distributed Agile sprint and task platform. It is designed to demonstrate backend engineering fundamentals through clear service boundaries, secure identity, reliable events, automated tests, and containerized local development.

## Phase 0 scope

This phase establishes the repository conventions and local infrastructure only:

- Java 21 and a shared Maven parent for the Spring services.
- Spring Boot 4.2.1 with Spring Cloud 2026.0.1 (Paddington).
- PostgreSQL with three isolated databases: `sprintpulse_auth`, `sprintpulse_project`, and `sprintpulse_notification`.
- Redis 7 and RabbitMQ 4 Management.
- Local-only RSA-3072 key-generation scripts.
- Environment-variable based credentials; no private keys or `.env` files are committed.

The application services are added in later phases. The root POM is a parent POM now; later service POMs will inherit from it. This keeps dependency and plugin versions consistent without forcing the React frontend into Maven.

## Prerequisites

- Docker Desktop running.
- Git.
- Java 21 LTS and Maven (Maven Wrapper will be added with the first Java service).
- OpenSSL available on PATH only when generating local JWT keys.

## Start infrastructure (Windows PowerShell)

```powershell
Copy-Item .env.example .env
notepad .env
# Replace both CHANGE_ME values with local-only passwords, then save.
docker compose config
docker compose up -d
docker compose ps
```

## Start infrastructure (Git Bash)

```bash
cp .env.example .env
# Edit .env and replace both CHANGE_ME values.
docker compose config
docker compose up -d
docker compose ps
```

## Verify the containers

```powershell
docker compose exec postgres psql -U sprintpulse -d postgres -c "\l"
docker compose exec redis redis-cli ping
docker compose exec rabbitmq rabbitmq-diagnostics -q ping
```

Expected results:
- PostgreSQL database list includes `sprintpulse_auth`, `sprintpulse_project`, and `sprintpulse_notification`.
- Redis prints `PONG`.
- RabbitMQ exits successfully and prints no error.

RabbitMQ Management UI: http://localhost:15672 (credentials are the values in your local `.env`).

## Generate development RSA keys

PowerShell:

```powershell
./infra/keys/generate-keys.ps1
```

Git Bash:

```bash
bash infra/keys/generate-keys.sh
```

The private key is ignored by Git. Do not commit either key. The generated keys are local-development credentials, not production key-management practice.

## Stop and reset

```powershell
docker compose down
# Destructive: removes local database/broker/cache data volumes.
docker compose down -v
```

## Architecture decision records

### ADR-001: Shared Maven parent for backend services

Use one root Maven parent POM. Each Spring service remains a separately deployable application with its own artifact, runtime, database, and Docker image, while inheriting Java, Spring Boot, Spring Cloud, and plugin versions. The frontend remains an independent Node/Vite project. This is a practical balance between consistent dependency management and independent service deployment.

### ADR-002: Database per service on one local PostgreSQL container

A single PostgreSQL container reduces laptop memory use, while three separate databases preserve logical ownership. Services must not query another service's database; cross-service data is obtained through APIs or events. Separate database credentials can be introduced when service containers are added.

### ADR-003: Infrastructure-first local workflow

PostgreSQL, Redis, and RabbitMQ are brought up before application services. This lets a beginner verify each dependency independently and makes troubleshooting more manageable.

## Compatibility notes verified 2026-12-29

- Spring Boot `4.2.1` is the current 4.2 patch found for this phase.
- Spring Cloud `2026.0.1` is the Paddington train and its official compatibility page lists Spring Boot `4.2.1`.
- Gateway WebFlux starter: `org.springframework.cloud:spring-cloud-starter-gateway-server-webflux`. Do not use the old generic `spring-cloud-starter-gateway` coordinate for the new server variant.
- Reactive Gateway should use the reactive Resilience4j starter: `org.springframework.cloud:spring-cloud-starter-circuitbreaker-reactor-resilience4j`. Servlet services use `spring-cloud-starter-circuitbreaker-resilience4j`.
- Flyway: use Spring Boot's `org.springframework.boot:spring-boot-starter-flyway` plus the PostgreSQL database module required by the selected Flyway release; validate this pairing in the service module before locking it.
- OpenAPI: `org.springdoc:springdoc-openapi-starter-webmvc-ui` or `springdoc-openapi-starter-webflux-ui` version `3.2.1` for Boot 4.2.x.
- Spring Boot 4 defaults to Jackson 3 (`tools.jackson`). Avoid copying Jackson 2 customization examples (`com.fasterxml.jackson.databind.ObjectMapper`) into Boot 4 services without checking migration guidance.
- MapStruct `1.7.0` is available; the parent manages both API and annotation processor versions. Explicit mapper classes are also valid and avoid annotation-processing setup for small DTO mappings.

The exact starters for Spring Security, Data JPA, AMQP, Redis, Actuator, Validation, and Testcontainers will be declared per service in its own POM during the relevant phase. This avoids adding unrelated dependencies to every service.

## Internship-friendly extension ideas (later phases)

- Add an API request collection and documented error examples.
- Include a small seeded demo workspace with clearly separated roles.
- Add tests for refresh-token replay, sprint concurrency, optimistic locking, and duplicate event delivery.
- Add a short architecture decision record for every major trade-off.
- Add a k6 load-test script and publish only measurements you actually ran, including machine and test conditions.
- Add a concise troubleshooting guide for Docker, ports, migrations, and JWT keys.

## Git workflow

Phase 0 commit:

```bash
git add pom.xml docker-compose.yml .env.example .gitignore README.md infra/
git commit -m "chore(infra): establish SprintPulse local foundation"
```
