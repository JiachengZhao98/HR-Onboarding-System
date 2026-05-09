# Housing Service

Manages company-provided housing — facility records, roommate assignments,
and facility-issue reports.

- **Port:** 9003
- **Database:** MySQL — `housing_db`

## Endpoints

| Prefix | Audience |
| --- | --- |
| `/housing` | Employee — view own housing assignment, submit reports |
| `/housing/hr` | HR — manage facilities, assignments, view reports |

## Run

```bash
./mvnw spring-boot:run
```

Eureka + Config Server must already be up.

## Configuration

Copy both `application.yml.example` and `bootstrap.yml.example` and fill in:

- `spring.datasource.*` — MySQL instance
- `jwt.secret` — must match the rest of the cluster
