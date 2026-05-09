# Backend — HR Onboarding System

Spring Boot 2.7 / Spring Cloud 2021.0.3 microservice cluster.

## Services

| Module | Port | README |
| --- | --- | --- |
| Eureka | 8761 | [Eureka/README.md](Eureka/README.md) |
| SpringCloudConfigServer | 8888 | [SpringCloudConfigServer/README.md](SpringCloudConfigServer/README.md) |
| GatewayService | 9000 | [GatewayService/README.md](GatewayService/README.md) |
| EmployeeService | 9001 | [EmployeeService/README.md](EmployeeService/README.md) |
| HousingService | 9003 | [HousingService/README.md](HousingService/README.md) |
| EmailService | 9004 | [EmailService/README.md](EmailService/README.md) |
| AuthenticationService | 9005 | [AuthenticationService/README.md](AuthenticationService/README.md) |
| Exception | 9006 (lib) | [Exception/README.md](Exception/README.md) |
| ApplicationService | from config | [ApplicationService/README.md](ApplicationService/README.md) |

## Startup Order

1. `Eureka` — service registry must be up first.
2. `SpringCloudConfigServer` — pulls config from the remote Git repo.
3. Everything else — registers with Eureka, fetches its config from 8888.

## Running a Service

Each module is a standalone Spring Boot app:

```bash
cd <Service>
./mvnw spring-boot:run
```

…or build a fat jar:

```bash
./mvnw clean package
java -jar target/<artifact>-<version>.jar
```

## Configuration

Real `application.yml` and `bootstrap.yml` files are **git-ignored**. Copy the
`*.example` template in each service's `src/main/resources/` and fill in the
values for your environment. See the root [README](../README.md#1-configure-secrets)
for the full list.

## Shared Module

`Exception/` is not a runnable service — it's a JAR dependency consumed by the
other services for common error types. It's built automatically when the
parent service runs `mvn`.
