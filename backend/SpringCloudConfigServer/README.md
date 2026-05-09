# Spring Cloud Config Server

Centralized configuration server. Other services fetch their `application-*`
properties from here at startup via `bootstrap.yml`.

- **Port:** 8888
- **Backing store:** a Git repo (URL set in `application.yml` →
  `spring.cloud.config.server.git.uri`)

## Run

```bash
./mvnw spring-boot:run
```

Start this **after** Eureka and **before** the downstream services.

## How services pull config

Each downstream service's `bootstrap.yml` declares:

```yaml
spring:
  cloud:
    config:
      name: <service-name>
      uri: http://localhost:8888
      label: main
```

The server then serves `<service-name>-<profile>.yml` from the Git repo
specified in `application.yml`.

## Encrypted values

The server can decrypt `{cipher}…` values using `encrypt.key` (symmetric).
**Set this via the `ENCRYPT_KEY` environment variable in any non-local
environment** — never commit the real key.

```yaml
encrypt:
  key: ${ENCRYPT_KEY:change-me}
```

To encrypt a value:

```bash
curl -X POST --data-urlencode "<plain-text>" http://localhost:8888/encrypt
```

See `application.yml.example` for the full configuration.
