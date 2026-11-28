# Spa Studio

Appointment booking for spa and wellness centres. Customers book treatments online; receptionists run a studio's
treatments, specialists and schedules; specialists confirm or decline bookings; admins manage studios and users.

Full-stack project: **Spring Boot 3 / Java 17 / PostgreSQL** REST API with JWT authentication, and a **React** client.
The UI is in Bulgarian.

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

## Features

| Role | What they can do |
|------|------------------|
| **Customer** | Register, log in, reset a forgotten password by email, pick a studio / treatment / specialist, see only the free time slots, book, cancel, edit their profile |
| **Specialist** | Manage their own working schedule, approve or reject incoming bookings (the customer is notified by email) |
| **Receptionist** | Manage their studio: treatments, specialists and their schedules, book on behalf of customers |
| **Admin** | Create and edit studios, professions and users of any role |

Also: email reminder 24 hours before an appointment (scheduled job), and a double-booking guarantee (see below).

## Architecture

```mermaid
flowchart LR
    Browser["React SPA<br/>(role-based routes)"] -- "REST + Bearer JWT" --> Filter
    subgraph API["Spring Boot"]
        Filter["JwtAuthFilter<br/>+ SecurityConfig rules"] --> Controllers
        Controllers["Controllers<br/>@PreAuthorize"] --> Services
        Services["Services<br/>booking, slots, users"] --> Repos["Spring Data JPA"]
        Services --> Mail["MailService<br/>+ ReminderScheduler"]
    end
    Repos --> DB[("PostgreSQL<br/>Flyway migrations")]
    Mail --> SMTP[("SMTP")]
```

Packages under `com.spawellness`: `controller` → `service` → `repository` → `model` (JPA entities, `User` with joined
inheritance for the four roles), `dto`, `security` (JWT filter and principal), `config`, `exception`, `scheduler`.

## Running it locally

Requirements: Java 17, Node 20+, Docker (or any PostgreSQL 14+ with a database `spa_wellness`).

```bash
docker compose up -d                                   # PostgreSQL on :5432
SPRING_PROFILES_ACTIVE=demo ./gradlew bootRun          # API on :8080, loads demo data
cd frontend && npm install && npm start                # UI on :3000, proxies /api to :8080
```

Without the `demo` profile only the empty schema is created.
On Windows PowerShell set the profile with `$env:SPRING_PROFILES_ACTIVE="demo"` first.

### Demo accounts (profile `demo` only, never use these anywhere real)

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@spaservices.bg` | `Admin123!` |
| Receptionist | `reception.aqua@spaservices.bg` | `Spa12345!` |
| Specialist | `stefan.massage@spaservices.bg` | `Spa12345!` |
| Customer | register in the UI | |

Seeded schedules cover the 14 days after the first start.

### Configuration

All settings are environment variables; defaults suit local development.

| Variable | Purpose | Default |
|----------|---------|---------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL | local `spa_wellness` / `tad` / `tad` |
| `JWT_SECRET` | HMAC key, **at least 32 characters**. If unset a random key is used and every login is invalidated on restart | random |
| `FRONTEND_URL` | CORS origin and base of the password-reset link | `http://localhost:3000` |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP for resets, confirmations, reminders (Gmail needs an app password). Without it the app runs; mails are logged as failed | Gmail, empty credentials |
| `SPRING_PROFILES_ACTIVE` | `demo` loads the demo data | none |

## Security model

* **Stateless JWT.** `POST /api/login/` returns a token (10 h). `JwtAuthFilter` validates it on every request and
  builds the principal (`id`, `email`, `role`). Passwords are stored with BCrypt.
* **Everything under `/api` requires a token** except login, register and the password-reset endpoints.
  Missing or invalid token → `401`, authenticated but not allowed → `403`.
* **Role rules** live in one place, `SecurityConfig` (e.g. only `ADMIN` lists users or creates studios; `ADMIN` and
  `RECEPTIONIST` manage treatments and specialists). **Ownership rules** are `@PreAuthorize` expressions that call
  one bean, `AccessRules` (`@access.specialist(authentication.principal, #id)` etc.):
  * a receptionist works **only inside their own studio**: its settings, its specialists, their schedules,
    bookings and treatments (a treatment belongs to the studios of its specialists);
  * a specialist manages only their own schedule and bookings;
  * a customer sees only their own profile and appointments, books only for themselves and can only cancel.
* A user cannot change their own role, and the password-reset token (a JWT with a different `type`) is rejected as
  a login token.
* The forgot-password endpoint answers identically for known and unknown emails.
* The React route guard (`RequireRole`) only hides pages; the API is what enforces access.

## Design decisions worth knowing

* **No double bookings.** `AppointmentService.create` runs in a transaction, takes a `PESSIMISTIC_WRITE` lock on
  the specialist's schedule row, then checks for an overlapping non-cancelled appointment. Two simultaneous requests
  for one slot: one succeeds, the other gets `409 Conflict`. `BookingIntegrationTest` races 10 threads over 10 rounds and fails
  if the lock is removed.
* **Free slots are computed, not stored.** For a treatment of *n* minutes the service walks each working window in
  15-minute steps and drops steps that overlap an active appointment or start within the next hour
  (`AvailableSlotsTest`).
* **Schema owned by Flyway.** `V1__init_schema.sql` is the baseline; Hibernate runs with `ddl-auto=validate`, so
  an entity that drifts from the schema fails at startup (and in CI). Demo data is a separate Flyway location
  (`db/demo`) enabled only by the `demo` profile. A database created before Flyway was introduced is adopted as
  version 1 (`baseline-on-migrate`).
* **Errors are mapped in one place.** Controllers contain no `try/catch`; services throw typed exceptions
  (`NotFoundException` → 404, `ConflictException` → 409, `IllegalArgumentException` → 400) and
  `CustomExceptionHandler` turns them into `{"message": "..."}`. Unexpected exceptions are logged and answered with
  a generic 500, so stack details never reach the client.

## Tests

```bash
./gradlew test
```

The integration tests start a real PostgreSQL inside the JVM (`io.zonky.test:embedded-postgres`), so no Docker is
needed locally or in CI. They cover: all migrations plus entity validation, the authorization rules (anonymous /
customer / admin, privilege escalation, token misuse, a receptionist reaching into another studio), the error
format, and concurrent booking. `AvailableSlotsTest` is a plain unit
test. GitHub Actions (`.github/workflows/ci.yml`) runs the backend tests and the frontend build on every push.

## API overview

| Area | Endpoints |
|------|-----------|
| Auth | `POST /api/login/`, `POST /api/login/forgot-password`, `POST /api/login/reset-password`, `POST /api/register` |
| Users | `GET /api/user/all` (admin), `GET /api/user/{id}` (self, or a specialist you manage), `PUT /api/user/{id}` (self or admin), `POST/PUT /api/user/specialist`, `DELETE /api/user/{id}`, `GET /api/user/specialists/...` |
| Studios, professions | `GET /api/spa-studio/...`, `GET /api/profession/...`; writes are admin (a receptionist may `PUT` their own studio) |
| Treatments | `GET /api/treatment/all/studio/{id}`; `POST/PUT/DELETE` for admin and the receptionist of the specialists' studio |
| Schedules | `GET /api/schedule/{specialistId}`; `POST/PUT/DELETE` for the specialist, the receptionist of their studio, admin |
| Appointments | `GET /api/appointment/available?serviceId&specialistId`, `POST /api/appointment/create`, `PATCH /api/appointment/{id}/status`, `GET /api/appointment/customer/{id}`, `GET /api/appointment/specialist/{id}` |

## Known limitations / next steps

* User-facing messages are Bulgarian strings in the services; a message bundle would allow other languages.
* The JWT lives in `localStorage` (simple, but exposed to XSS); an `HttpOnly` cookie would be stronger.
* No refresh tokens, no rate limiting on login, a reset link can be used more than once within its 15 minutes.
* Create React App is no longer maintained; Vite would be the migration target.
* No frontend tests; no Dockerfile for the application itself.
