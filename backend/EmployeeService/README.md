# Employee Service

Owns employee profiles, personal information, and uploaded personal documents
(driver's license, etc.). Splits routes by audience: employees act on their
own record; HR can list and manage all employees.

- **Port:** 9001
- **Database:** MySQL (managed via centralized config / RDS)
- **AWS S3:** used for personal document upload

## Endpoints

| Prefix | Audience |
| --- | --- |
| `/employees` | Authenticated employee — read/update own profile |
| `/employees/hr` | HR — search, list, manage all employees |

Postman collection: `HR_OnBoarding_System.postman_collection.json`.

## Run

```bash
./mvnw spring-boot:run
```

Eureka + Config Server must already be up.

## Configuration

Copy both:

- `bootstrap.yml.example` → `bootstrap.yml` (sets service name, points at
  Config Server, declares the JWT secret)
- `application.yml.example` → `application.yml` (AWS S3 credentials for
  document upload)

DB connection details come from the central Spring Cloud Config repo.

### S3

The service expects environment variables (or values in `application.yml`):

```
AWS_ACCESS_KEY_ID
AWS_SECRET_ACCESS_KEY
AWS_REGION         (default us-east-1)
AWS_S3_BUCKET
```
