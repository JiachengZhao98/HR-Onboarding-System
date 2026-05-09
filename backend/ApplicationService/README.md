# Application Service

Owns the new-hire **onboarding application** — the form a new employee fills
in, plus the supporting documents (visa documents, ID scans) they upload to
S3. HR reviews and approves/rejects applications here.

- **Port:** configured remotely via the Spring Cloud Config repo
- **Database:** MySQL — `application_db`
- **AWS S3:** used for document upload

## Endpoints

| Prefix | Purpose |
| --- | --- |
| `/applications` | Submit, fetch, and review onboarding applications |
| `/documents` | Upload / download supporting documents (S3-backed) |

Postman collection: `ApplicationService.postman_collection.json`.

## Run

```bash
./mvnw spring-boot:run
```

Eureka + Config Server must already be up.

## Configuration

Copy `bootstrap.yml.example` → `bootstrap.yml` and fill in:

- `spring.datasource.url / username / password`
- `jwt.secret`
- `aws.s3.access-key / secret-key / bucket-name` and `aws.region`

The bootstrap file holds the datasource because the `name: app-service`
profile in the remote config repo expects it. Service-specific overrides
(port, etc.) come from the Config Server.
