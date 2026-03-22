# PAYG Solar Backend (Sun King–style assignment)

Spring Boot 3 + JPA + H2 (dev) / PostgreSQL (Docker). Manages **customers**, **devices**, **assignments**, **payments**,
and **LOCKED / ACTIVE** device state for overdue installments.

**Stack:** Java 17, Spring Boot 3, Spring Data JPA, Spring Security (RBAC), Spring Retry, Spring AMQP (optional RabbitMQ),
Springdoc OpenAPI, H2 / PostgreSQL.

## Quick reference (for reviewers & demos)

| What | Value |
|------|--------|
| **Base URL (local)** | http://localhost:8080 |
| **Swagger UI** | http://localhost:8080/swagger-ui.html — click **Authorize** → **basicAuth** before **Try it out** |
| **OpenAPI JSON** | http://localhost:8080/api-docs |
| **Health (no auth)** | http://localhost:8080/actuator/health |
| **ADMIN user** | Username **`admin`**, password **`admin`** |
| **AGENT user** | Username **`agent`**, password **`agent`** |
| **Internal users in DB?** | **No.** Admin/agent are **in-memory** (`SecurityConfig`). No SQL to create them. Business data (customers, devices, …) is created via **REST** or SQL for testing only. |
| **Payment idempotency** | Client sends a unique **`idempotencyKey`** per payment intent (e.g. UUID). Repeating the same key returns the same payment row. |
| **H2 Console** | http://localhost:8080/h2-console — JDBC URL **`jdbc:h2:mem:paygdb`**, user **`sa`**, password **empty** |
| **Docker Compose ports** | **8080** app, **5432** Postgres, **5672** AMQP, **15672** Rabbit management (`guest` / `guest`) |

**Minimal happy path (Swagger, as `admin`):** `POST /customers` → `POST /devices` → `POST /devices/{id}/assign` →
`POST /payments` (retry with a **new** `idempotencyKey` if the mock gateway returns 503). Then `GET /devices/{id}/status`.

## Prerequisites

- **JDK 17+**
- **Maven 3.9+** (or use your IDE’s Maven integration)
- **Docker** (optional, for Postgres + RabbitMQ via `docker compose`)

## Run locally (H2 in-memory)

```bash
cd /path/to/task   # project root (where pom.xml lives)
mvn spring-boot:run
```

Almost all **JSON REST** endpoints require **HTTP Basic** (`admin`/`admin` or `agent`/`agent`). Swagger UI, OpenAPI
JSON, H2 console, mock gateway, and actuator health/info stay **public** (see Security section below).

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api-docs
- **H2 console:** http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:paygdb`)

By default **`app.rabbitmq.enabled=false`**, so no broker is required.

### RabbitMQ (optional — assignment bonus)

Queue: **`payg.payments.events`**. After a payment is **SUCCESS** or **FAILED**, a JSON message is published **only
after the DB transaction commits** (no stale reads for consumers).

**Local app + Rabbit in Docker:**

```bash
docker run -d --name rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management-alpine
mvn spring-boot:run -Dspring-boot.run.profiles=local-rabbit
```

Management UI: http://localhost:15672 (user `guest` / `guest`).

**Docker Compose:** `rabbitmq` service is included; the `app` service enables messaging via `application-docker.yml`.

## Docker (PostgreSQL + RabbitMQ)

```bash
docker compose up --build
```

Uses `application-docker.yml` (**Postgres + RabbitMQ**). The DB schema is loaded **once** when the Postgres data volume
is first created (`docker-entrypoint-initdb.d`). To reset DB data: `docker compose down -v`.

**Image only (multi-stage build):**

```bash
docker build -t payg-solar:local .
docker run --rm -p 8080:8080 payg-solar:local
```

For Postgres-backed runs, prefer `docker compose up` so `DB_HOST` and profiles are set. The `Dockerfile` uses **layer
caching** for Maven deps, runs as a **non-root** user, and **HEALTHCHECK** hits `/actuator/health` (**no auth**
required for that endpoint).

**Note:** `docker run … payg-solar:local` without Compose only starts the JAR with **default** profile (H2 in memory).
For Postgres + Rabbit, use **`docker compose up`**.

## Assignment deliverables (PDF checklist)

| Deliverable | Where in this repo |
|-------------|-------------------|
| Clean structure + Spring Boot | `src/main/java/com/sunking/payg/**` |
| README: setup, APIs, architecture, trade-offs | This file |
| Database schema | `src/main/resources/db/schema.sql` (H2), `schema-postgres.sql` (Postgres) |
| Swagger / OpenAPI | Run app → `/swagger-ui.html`, `/api-docs` (export as **Postman** from Swagger if needed) |
| REST APIs (customers, devices, payments, status) | See table below + Swagger |
| Mock mobile-money + retry | `MockMobileMoneyController`, `RestMobileMoneyGateway` (`@Retryable`) |
| Pagination / indexing / N+1 awareness | README + `Pageable`, `JOIN FETCH`, indexes in SQL |
| Optional: Docker | `Dockerfile`, `docker-compose.yml` |
| Optional: RabbitMQ payment events | `messaging/*`, `RabbitMqConfig`, enabled in `docker` / `local-rabbit` profile |
| Optional: RBAC Admin vs Agent | `SecurityConfig`, demo users **`admin`/`admin`**, **`agent`/`agent`** |
| Optional: AWS | Not deployed; describe target (EC2/ECS + RDS + optional S3) in interviews or add a short subsection later |

## REST API (assignment baseline)

| Method | Path                     | Purpose                                 |
|--------|--------------------------|-----------------------------------------|
| `POST` | `/customers`             | Create customer                         |
| `GET`  | `/customers/{id}`        | Customer detail                         |
| `GET`  | `/customers`             | List customers (`?page=&size=&sort=`)   |
| `POST` | `/devices`               | Register device (starts `INACTIVE`)     |
| `POST` | `/devices/{id}/assign`   | Assign to customer (`{"customerId":1}`) |
| `POST` | `/payments`              | Record payment + call mock mobile-money |
| `GET`  | `/payments/{customerId}` | Payment history (paginated)             |
| `GET`  | `/devices/{id}/status`   | PAYG status for ops / firmware checks   |

**Auth:** send **HTTP Basic** on the above API calls unless you use Swagger after **Authorize**. **`GET /customers`**
(list) and **`GET /customers/{id}`** use the same auth.

### Pagination & sorting (Spring Data)

List endpoints use **`page`** (0-based), **`size`**, and **`sort`**. In Swagger UI, open **GET** `/customers` or **GET**
`/payments/{customerId}` — those query parameters appear on the operation (via `@ParameterObject`).

**`sort` format:** `property,direction` where `direction` is `asc` or `desc`. For **multiple** fields, repeat the
parameter: `sort=amount,desc&sort=paidAt,asc` (order matters: first sort has highest precedence in Spring Data).

| Endpoint | Default (if you omit `sort`) | Common `sort` properties (JPA field names) |
|----------|------------------------------|---------------------------------------------|
| `GET /customers` | `id,asc` | `id`, `lastName`, `email`, `createdAt`, … |
| `GET /payments/{customerId}` | `paidAt,desc` | `paidAt`, `amount`, `id`, `status`, `createdAt`, … |

**Examples**

```http
GET /customers?page=0&size=10&sort=email,asc
GET /payments/1?page=0&size=20
GET /payments/1?sort=amount,desc&sort=paidAt,desc
```

Invalid property names in `sort` cause an error at runtime — use names that exist on the entity (`paidAt`, not `paid_at`).

**Swagger / OpenAPI:** [Swagger UI](http://localhost:8080/swagger-ui.html) shows these as query params; the **Payments**
operation description lists payment sorting examples. Raw spec: `/api-docs`.

### Testing the lock scheduler (cron)

Default cron is **`0 0 * * * *`** — job runs **once per hour** at minute `0` (see `app.locking.cron` in `application.yml`).
That is slow to test.

**Option A — faster cron (recommended)**

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local-cron
```

Profile `local-cron` sets the job to **every minute** (`0 * * * * *`). Combine with other profiles if needed, e.g.
`-Dspring-boot.run.profiles=local-cron,local-rabbit`.

**Option B — one-off override**

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--app.locking.cron=0/30\ *\ *\ *\ *\ *
```

(Every **30 seconds**; escape spaces for your shell if needed.)

**Spring cron format (6 fields):** `second minute hour day-of-month month day-of-week`.

**Make an assignment “overdue” for the job**

The job locks when: `today > next_due_date` **and**
`daysBetween(next_due_date, today) > grace_days_after_due`.

1. Create customer → register device → assign (normal flow).
2. Nudge dates in the DB (fastest):
   - **H2:** http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:paygdb`, user `sa`, empty password.  
     Run something like:  
     `UPDATE device_assignments SET next_due_date = DATE '2020-01-01' WHERE released_at IS NULL;`
   - **Postgres (Docker):** `docker compose exec postgres psql -U payg_user -d paygdb -c "UPDATE device_assignments SET next_due_date = '2020-01-01' WHERE released_at IS NULL;"`
3. Wait for the next tick (e.g. up to **1 minute** with `local-cron`).
4. **`GET /devices/{id}/status`** — expect **`deviceStatus`: `LOCKED`** (and logs from `DeviceLockingService` / scheduler at `DEBUG` for `com.sunking.payg`).

**Option C — no waiting:** call `DeviceLockingService.lockOverdueAssignments(ZoneId)` from a **unit test** or `@SpringBootTest` (not exposed as a REST API in this project).

### Mock mobile-money

- `POST http://localhost:8080/mock/mobile-money/charge` (hidden from Swagger)
- ~8% random `503` to exercise **Spring Retry** on the gateway client.
- Header `X-Mock-Fail: true` forces failure.

## Architecture (how to explain it)

1. **Relational model** — `customers`, `devices`, `device_assignments`, `payments` (see `src/main/resources/db/*.sql`).
2. **Assignment table** — time-bounded link customer ↔ device + **contract terms snapshot** (`total_cost`,
   `installment_amount`, `grace_days_after_due`, `next_due_date`).
3. **Payments** — append-only rows; **idempotency** via unique `idempotency_key`.
4. **Gateway** — `MobileMoneyGateway` + `RestMobileMoneyGateway` (`@Retryable` on transient HTTP errors).
5. **Transactions** — `PaymentTransactionalHelper` holds short `@Transactional` methods so the **HTTP call to the PSP is
   not inside one long DB transaction** (good interview talking point).
6. **Lock job** — `DeviceLockScheduler` runs hourly (`app.locking.cron`); `DeviceLockingService` sets `LOCKED` when
   `daysPastDue > graceDaysAfterDue`.
7. **Successful payment** — sets device `ACTIVE`, clears `locked_at`, extends `next_due_date` from the **payment date**
   by one day/week.

## Security (RBAC — assignment bonus)

**Scheme:** HTTP **Basic** authentication, **stateless** sessions (API-friendly).

| User    | Password (demo only) | Role   | Typical use                          |
|---------|----------------------|--------|--------------------------------------|
| `admin` | `admin`              | ADMIN  | Full operations + actuator (non-health) |
| `agent` | `agent`              | AGENT  | Field: payments, read customers, device status |

**Who can call what**

| Area | ADMIN | AGENT |
|------|:-----:|:-----:|
| `POST /customers` | Yes | No |
| `GET /customers`, `GET /customers/{id}` | Yes | Yes |
| `POST /devices`, `POST /devices/{id}/assign` | Yes | No |
| `GET /devices/{id}/status` | Yes | Yes |
| `POST /payments`, `GET /payments/{customerId}` | Yes | Yes |
| `GET /actuator/health`, `/actuator/info` | Yes (no auth) | Yes (no auth) |
| Other `/actuator/**` | Yes | No |
| `/mock/**`, Swagger, H2 console, OpenAPI JSON | Public (no auth) | Public |

**403** = authenticated but wrong role (JSON body, same shape as other API errors). **401** = missing/invalid Basic credentials.

**Swagger:** click **Authorize**, choose **basicAuth**, enter `admin` / `admin` (or `agent` / `agent`).

**curl**

```bash
curl -u admin:admin http://localhost:8080/customers
curl -u agent:agent http://localhost:8080/customers
# 403 for agent:
curl -i -u agent:agent -X POST http://localhost:8080/customers -H "Content-Type: application/json" -d '{}'
```

**Production:** replace `InMemoryUserDetailsManager` with DB users, OAuth2/OIDC, or IAM; do not ship default passwords.

## Trade-offs (interview-ready)

| Choice                                         | Why                                                                                                                                                                                |
|------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| PostgreSQL for prod                            | Strong constraints, indexing, mature ops; JSONB if you add flexible metadata later.                                                                                                |
| Denormalized `remaining_balance` on assignment | Faster reads for status endpoint; must stay consistent with payment rows in the **same transaction** as the ledger update.                                                         |
| Scheduler vs event-driven                      | Cron is simple; at scale, **due-date queues** or **outbox + Kafka** avoid full-table scans.                                                                                        |
| `JOIN FETCH` on idempotent payment lookup      | Avoids `LazyInitializationException` with `spring.jpa.open-in-view=false`.                                                                                                         |
| RabbitMQ for payment events                    | Decouples **side effects** (SMS, analytics, sync) from the HTTP thread; publish **after commit** so consumers see committed data. Kafka would suit higher replay/throughput needs. |
| Spring Security + in-memory RBAC              | Clear **ADMIN vs AGENT** for interviews; swap for real **UserDetailsService** + JWT/OIDC in production. |

## DB schema files

- H2: `src/main/resources/db/schema.sql`
- PostgreSQL: `src/main/resources/db/schema-postgres.sql`

## Possible interview questions (from this codebase)

- Why is **`device_assignments`** separate from **`devices`**?
- How do you define **“overdue by X days”** here? (`ChronoUnit.DAYS.between(nextDueDate, today) > graceDaysAfterDue`)
- Why not hold a **DB transaction open** while calling the payment provider?
- How does **idempotency** behave under **concurrent** duplicate `POST /payments`? (Unique constraint + `409` on
  conflict.)
- How would you scale **payment ingestion** to very high QPS? (Queue, batch insert, partition by customer, etc.)
- How does **RBAC** map to your URL rules? Why is **inventory** admin-only and **payments** agent-accessible?
