# HR Onboarding System

A microservices-based HR onboarding platform that lets new hires complete their
application, manage personal/visa/housing information, and lets HR review
applications, manage employees, and assign housing.

## Architecture

```
                    ┌──────────────────┐
                    │   React + Vite   │
                    │   (port 5173)    │
                    └────────┬─────────┘
                             │ HTTP / JWT
                             ▼
                  ┌──────────────────────┐
                  │  Gateway   (9000)    │
                  └────────┬─────────────┘
                           │
   ┌──────────┬────────────┼──────────┬─────────────┬─────────────┐
   ▼          ▼            ▼          ▼             ▼             ▼
 Auth      Employee    Housing   Application     Email       Exception
 (9005)    (9001)      (9003)      (— )          (9004)       (9006)

                  ┌────────────┐    ┌──────────────────┐
                  │  Eureka    │    │  Config Server   │
                  │  (8761)    │    │  (8888)          │
                  └────────────┘    └──────────────────┘
```

| Service | Port | Purpose |
| --- | --- | --- |
| **Eureka** | 8761 | Service discovery |
| **SpringCloudConfigServer** | 8888 | Centralized config (pulls from a Git repo) |
| **GatewayService** | 9000 | API gateway, routes to downstream services |
| **EmployeeService** | 9001 | Employee profiles, personal info, documents |
| **HousingService** | 9003 | Housing assignments and facility reports |
| **EmailService** | 9004 | Transactional email (registration links, etc.) |
| **AuthenticationService** | 9005 | Login, JWT issuance, user registration |
| **Exception** | 9006 | Shared exception types (library-style module) |
| **ApplicationService** | (config) | Onboarding application + S3 document upload |

## Stack

- **Backend:** Java 8, Spring Boot 2.7, Spring Cloud 2021.0.3 (Eureka, Gateway, Config), Spring Security + JWT, JPA/Hibernate, MySQL, AWS S3
- **Frontend:** React 18, Vite 5, React Router, Axios
- **Infra:** AWS RDS (MySQL), AWS S3 (document storage)

## Repository Layout

```
.
├── backend/                          # Spring Boot microservices
│   ├── ApplicationService/
│   ├── AuthenticationService/
│   ├── EmailService/
│   ├── EmployeeService/
│   ├── Eureka/
│   ├── Exception/                    # shared library
│   ├── GatewayService/
│   ├── HousingService/
│   └── SpringCloudConfigServer/
└── frontend/
    └── hr-onboarding-system/         # React + Vite app
```

## Local Setup

### 1. Configure secrets

Each backend service ships an `application.yml.example` and/or
`bootstrap.yml.example` under `src/main/resources/`. The real `.yml` files are
git-ignored. For each service:

```bash
cp src/main/resources/application.yml.example src/main/resources/application.yml
cp src/main/resources/bootstrap.yml.example   src/main/resources/bootstrap.yml
```

Then fill in:

- `spring.datasource.url / username / password` — your MySQL instance
- `jwt.secret` — any long random string (must match across all services)
- `aws.s3.access-key / secret-key / bucket-name` — AWS S3 credentials for document upload (Application & Employee services)
- `encrypt.key` (Config Server) — symmetric key used to decrypt `{cipher}…` values from the remote config repo

You can also export them as environment variables — the templates use
`${VAR:default}` placeholders.

### 2. Start the backend (in this order)

```bash
# 1. Discovery + config
cd backend/Eureka                  && ./mvnw spring-boot:run
cd backend/SpringCloudConfigServer && ./mvnw spring-boot:run

# 2. The rest (any order)
cd backend/AuthenticationService   && ./mvnw spring-boot:run
cd backend/EmployeeService         && ./mvnw spring-boot:run
cd backend/HousingService          && ./mvnw spring-boot:run
cd backend/ApplicationService      && ./mvnw spring-boot:run
cd backend/EmailService            && ./mvnw spring-boot:run
cd backend/GatewayService          && ./mvnw spring-boot:run
```

The `Exception` module is a shared library — built automatically as a
dependency, no need to run.

### 3. Start the frontend

```bash
cd frontend/hr-onboarding-system
npm install
npm run dev
```

Open http://localhost:5173.

### 4. Seed data (optional)

Initial user rows for testing live in
`backend/AuthenticationService/dummydata.sql`.

## Postman Collections

- `HR_OnBoarding_System.postman_collection.json` (root)
- `backend/ApplicationService/ApplicationService.postman_collection.json`
- `backend/EmployeeService/HR_OnBoarding_System.postman_collection.json`
- `backend/EmailService/HR_Email.postman_collection.json`

## Security Notes

- All secrets (DB credentials, AWS keys, JWT secret) **must** be supplied via
  the local `application.yml` / `bootstrap.yml` (git-ignored) or environment
  variables. Never commit them.
- See [`backend/AuthenticationService/README.md`](backend/AuthenticationService/README.md)
  for how registration tokens and JWTs are minted.
