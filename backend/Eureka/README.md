# Eureka

Spring Cloud Netflix Eureka **service registry**. Every other backend service
registers with this instance on startup and discovers peers through it.

- **Port:** 8761
- **Dashboard:** http://localhost:8761

## Run

```bash
./mvnw spring-boot:run
```

This service must be up before the other Spring Boot services start —
otherwise registration fails and inter-service calls won't resolve.

## Config

`bootstrap.yml` points at the Config Server (`http://localhost:8888`) for
profile-specific overrides. `application.yml` keeps Eureka itself from trying
to register with another Eureka:

```yaml
eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
```

See `application.yml.example` and `bootstrap.yml.example`.
