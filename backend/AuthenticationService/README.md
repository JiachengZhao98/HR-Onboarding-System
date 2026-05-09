# Authentication Service

Handles user **registration, login, and JWT issuance**. Other services validate
incoming JWTs against the same `jwt.secret`.

- **Port:** 9005
- **Database:** MySQL — `authentication_db`

## Endpoints

`@RequestMapping` is at the class root (no global prefix).

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/login` | Username + password → JWT |
| POST | `/register` | Complete registration via emailed token |
| POST | `/generate-token` | HR generates a registration link / token |
| GET  | `/validate` | Validate a JWT (used by other services) |
| GET  | `/getemail` | Resolve email by username |
| GET  | `/getemailbyid` | Resolve email by user id |
| PATCH | `/update-status` | Activate / deactivate a user |

## Run

```bash
./mvnw spring-boot:run
```

Requires Eureka and Config Server to be up.

## Configuration

Copy `application.yml.example` → `application.yml` and set:

- `spring.datasource.url / username / password` — MySQL instance
- `jwt.secret` — **must match** the value used by all other services that
  validate JWTs
- `jwt.expiration` — token lifetime in ms (default 1h)
- `app.registration.token.expiration.hours` — how long a registration link
  remains valid (default 3h)

## Seed Data

`dummydata.sql` inserts three test users (john, sara, emma) with placeholder
passwords. Useful for local development; **do not** apply against a real
environment.
