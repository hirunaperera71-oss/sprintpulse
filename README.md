# SprintPulse — Phase 1: Discovery Service + API Gateway

Phase 1 adds the service-discovery and edge-routing foundation to the Phase 0 infrastructure.

## Included
- Eureka Discovery Service on `8761`.
- Reactive Spring Cloud API Gateway on `8080`.
- Explicit routes for the future `auth-service`, `project-service`, and `notification-service`.
- Eureka-based `lb://` routing and optional discovery-locator routes.
- CORS configuration from `ALLOWED_ORIGINS`.
- `X-Correlation-Id` generation/validation and propagation.
- Redis-backed request rate limiting.
- Resilience4j circuit breaker with a JSON fallback.
- JWT validation at the edge using a remote JWKS endpoint.
- Removal of untrusted identity headers and creation of trusted identity headers after JWT validation.
- SSE-friendly notification route configuration.
- Actuator health/info endpoints and tests.

## Prerequisites
- Java 21
- Docker Desktop (for Redis from Phase 0)
- Maven 3.9+
- Phase 0 infrastructure running

## 1. Configure Phase 0
From the Phase 0 project root, make sure `.env` exists and has local values for the PostgreSQL and RabbitMQ passwords. Start the infrastructure:

```powershell
docker compose up -d
docker compose ps
```

Phase 1 uses the Redis container from Phase 0. It does not need PostgreSQL or RabbitMQ directly.

## 2. Build Phase 1
Extract this ZIP into the Phase 0 project root, so the folder layout is:

```text
sprintpulse/
  pom.xml
  docker-compose.yml
  discovery-service/
  api-gateway/
```

The Phase 1 root `pom.xml` replaces the Phase 0 root POM with a multi-module parent. It retains the Phase 0 versions.

```powershell
mvn -version
mvn clean verify
```

## 3. Generate / configure JWT public key
The gateway validates tokens against a JWKS endpoint. The later Auth Service must publish a JWKS document at the configured URL.

Default:
`http://localhost:8081/.well-known/jwks.json`

Set `JWT_JWK_SET_URI` in `.env` if the Auth Service uses another URL. The gateway intentionally does not accept unsigned tokens or trust identity headers supplied by clients.

For local integration tests before Auth Service exists, a valid JWT issuer/JWKS provider is required. The gateway itself and Eureka can start without the JWKS endpoint being available; token-protected requests will fail closed until it is available.

## 4. Start services (two PowerShell windows)

Window 1:
```powershell
mvn -pl discovery-service spring-boot:run
```

Window 2:
```powershell
mvn -pl api-gateway spring-boot:run
```

Or build jars and run:
```powershell
mvn clean package
java -jar discovery-service/target/discovery-service-0.1.0-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-0.1.0-SNAPSHOT.jar
```

## 5. Verify on Windows PowerShell

Eureka:
```powershell
Invoke-WebRequest http://localhost:8761/actuator/health
```
Open `http://localhost:8761` in a browser.

Gateway:
```powershell
Invoke-WebRequest http://localhost:8080/actuator/health
```

Check a public health route:
```powershell
Invoke-WebRequest http://localhost:8080/actuator/health
```

Check that the gateway creates a correlation ID:
```powershell
$response = Invoke-WebRequest http://localhost:8080/actuator/health
$response.Headers["X-Correlation-Id"]
```

The gateway health endpoint is intentionally public. Business routes require a valid JWT.

Redis:
```powershell
docker compose exec redis redis-cli ping
```
Expected: `PONG`.

## Route map

| Public path | Destination | Security |
|---|---|---|
| `/api/v1/auth/**` | `lb://AUTH-SERVICE` | Public at gateway; Auth Service owns login/register policy |
| `/api/v1/projects/**` | `lb://PROJECT-SERVICE` | JWT required |
| `/api/v1/sprints/**` | `lb://PROJECT-SERVICE` | JWT required |
| `/api/v1/tasks/**` | `lb://PROJECT-SERVICE` | JWT required |
| `/api/v1/notifications/**` | `lb://NOTIFICATION-SERVICE` | JWT required; SSE supported |

The three downstream services are intentionally not part of Phase 1. A route returns a service-unavailable response until its service registers with Eureka.

## Security notes
- JWT signature, expiry, issuer, and standard claims are validated by Spring Security's reactive resource-server support.
- `JWT_ISSUER` must match the issuer claim in tokens.
- The Auth Service must publish a compatible RSA JWKS key with the matching `kid`.
- Client-supplied `X-User-Id`, `X-User-Roles`, and `X-User-Email` are removed. After JWT authentication, the gateway creates these headers from validated claims.
- Downstream services must only accept traffic from trusted internal infrastructure and must not treat these headers as authentication when directly exposed to the public internet.
- Redis rate limiting is enabled on project, sprint, task, and notification routes. It keys requests by authenticated subject, falling back to remote address for anonymous requests.
- Do not use the development configuration as a production deployment without TLS, secret management, network policies, and operational review.

## Tests
```powershell
mvn -pl api-gateway test
mvn -pl discovery-service test
```

## Troubleshooting
- **Port already in use:** check ports `8080`, `8761`, and `6379`.
- **Gateway starts but business route fails:** expected until the relevant service registers in Eureka.
- **401 on protected route:** provide a correctly signed, unexpired JWT from the configured issuer/JWKS.
- **Redis rate limiter error:** confirm `docker compose ps` shows Redis healthy.
- **No Eureka registration:** ensure discovery starts first and both services use the same `defaultZone`.

## Conventional Commit
```bash
git add pom.xml discovery-service api-gateway README.md
git commit -m "feat(platform): add service discovery and reactive API gateway"
```
