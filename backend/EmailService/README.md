# Email Service

Sends transactional email — most importantly the registration link HR
generates for each new hire.

- **Port:** 9004
- **External:** SMTP (credentials supplied via the central Config Server)

## Endpoints

| Prefix | Purpose |
| --- | --- |
| `/email` | Send templated emails (registration link, notifications) |

Postman collection: `HR_Email.postman_collection.json`.

## Run

```bash
./mvnw spring-boot:run
```

Eureka + Config Server must already be up.

## Configuration

The local files only declare the service name and point at the Config Server
— SMTP credentials live in the remote config repo (typically
`{cipher}…`-encrypted, decrypted by the Config Server using its
`encrypt.key`).

Copy `bootstrap.yml.example` → `bootstrap.yml`. `application.yml.example` is
provided as a placeholder and is empty by design.
