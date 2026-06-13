# CodeMetrics

CodeMetrics is a multi-user Codeforces leaderboard application built with React,
Spring Boot, PostgreSQL, Kafka, and Docker Compose.

## Configuration Profiles

The backend has two explicit configuration profiles:

- `dev` is the default profile. It uses local Docker services and enables
  Flyway baselining for databases created before migrations were introduced.
- `prod` requires database and Kafka environment variables, disables SQL
  logging, validates the Flyway-managed database schema, and enables secure
  cross-site session cookies.

Secrets are not stored in application configuration. See `.env.example` for the
supported environment variables.

## Local Development

Start PostgreSQL and Kafka:

```bash
docker compose up -d postgres kafka
```

Start the backend:

```bash
cd codemetrics-app-backend/codemetrics
./mvnw spring-boot:run
```

Start the frontend in another terminal:

```bash
cd CodeMetrics_Frontend
npm ci
npm run dev
```

The Vite development server proxies `/api` requests to
`http://localhost:8080`.

## Full Docker Stack

Build and run the frontend, backend, PostgreSQL, and Kafka together:

```bash
docker compose up --build
```

Open `http://localhost:3000`. Nginx serves the React application and proxies
same-origin `/api` requests to Spring Boot. The backend is also available on
`http://localhost:8080`, and its public deployment health check is:

```text
http://localhost:8080/actuator/health
```

Docker Compose waits for PostgreSQL, Kafka, and the backend to become healthy
before starting dependent services. Override exposed ports with
`FRONTEND_PORT`, `BACKEND_PORT`, `POSTGRES_PORT`, and `KAFKA_PORT`.

## Override Development Defaults

Spring reads environment variables directly. For example:

```bash
POSTGRES_PASSWORD=my-local-password POSTGRES_PORT=5436 ./mvnw spring-boot:run
```

Docker Compose also accepts the variables documented in `.env.example`:

```bash
POSTGRES_PASSWORD=my-local-password docker compose up -d
```

The backend and Docker Compose values must match.

## Production Profile

Set the required variables before starting the backend:

```bash
export SPRING_PROFILES_ACTIVE=prod
export DATABASE_URL=jdbc:postgresql://database-host:5432/codemetrics
export DATABASE_USERNAME=codemetrics_user
export DATABASE_PASSWORD=replace-with-a-secret
export KAFKA_BOOTSTRAP_SERVERS=kafka-host:9092

./mvnw spring-boot:run
```

Production also supports:

- `PORT`, default `8080`
- `KAFKA_CONSUMER_GROUP`, default `cf-leaderboard-group`
- `FLYWAY_BASELINE_ON_MIGRATE`, default `false` in production
- `SESSION_COOKIE_SECURE`, default `true` in production
- `SESSION_COOKIE_SAME_SITE`, default `none` in production
- `VITE_BACKEND_LINK`, backend URL used when building the frontend

Never commit real production secrets. Supply them through the deployment
platform's secret manager.

## Database Migrations

Flyway owns the database schema. Migrations live in:

```text
codemetrics-app-backend/codemetrics/src/main/resources/db/migration
```

Create a new versioned migration for every schema change, for example:

```text
V2__add_rating_history.sql
```

Do not edit a migration after it has been applied. Hibernate uses
`ddl-auto=validate`, so startup fails if entity mappings and the migrated schema
do not match.

The development profile enables `baseline-on-migrate` only to adopt the
existing local Hibernate-created schema. Production keeps it disabled by
default so an unmanaged non-empty database fails safely.

## Backend Package Structure

The Spring Boot backend follows a conventional layered package layout:

```text
com.sarafaraj.codemetrics
├── client       External Codeforces API integration
├── config       Spring Security and application configuration
├── controller   HTTP API endpoints
├── dto          API and integration data-transfer objects
├── event        Kafka events and consumers
├── exception    Shared API exceptions and handlers
├── model        JPA entities
├── repository   Spring Data repositories
└── service      Application business logic
```

`CodemetricsApplication` remains in the root package so Spring automatically
discovers every package below it.

## Verification

```bash
cd codemetrics-app-backend/codemetrics
./mvnw test

cd ../../CodeMetrics_Frontend
npm run lint
npm run build
```

## Continuous Integration

GitHub Actions runs three independent quality gates on pushes and pull
requests:

- Compiles and packages the Spring Boot backend with Java 21.
- Audits, lints, and builds the React frontend with Node.js 22.
- Builds both production Docker images after application checks pass.

Dependabot checks Maven, npm, Docker, and GitHub Actions dependencies weekly.
