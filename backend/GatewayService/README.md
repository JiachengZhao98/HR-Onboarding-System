# Gateway Service

Spring Cloud Gateway. Single public entry point for the frontend — routes
requests to the right downstream microservice using Eureka service discovery.

- **Port:** 9000
- **Eureka client:** yes (`@EnableEurekaClient`)

## Run

```bash
./mvnw spring-boot:run
```

Bring up Eureka (8761) and the Config Server (8888) first.

## Routing

Routes are defined in the centralized config repo served by the Spring Cloud
Config Server (look for `gateway-service-<profile>.yml`). The frontend's
[`axiosClient.js`](../../frontend/hr-onboarding-system/src/apis/axiosClient.js)
uses `http://localhost:9000` as its `axiosGatewayClient` base URL.

## Config

`bootstrap.yml` only points at the Config Server — see
`bootstrap.yml.example`. Route definitions live in the remote config repo.

## CORS

CORS is handled at the gateway level. **Do not also configure CORS in
downstream services** — duplicate CORS headers will break browser calls
(noted in the frontend axios client).
