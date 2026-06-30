# Enterprise Bank Security Backend

Spring Boot 3 backend for a secure banking API. It includes JWT login, role-based authorization, account viewing, deposits, withdrawals, loans, credit cards, and customer support tickets.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Security with stateless JWT
- Spring Data JPA
- Bean Validation
- H2 local database
- OpenAPI Swagger UI
- Actuator health endpoints

## Run

```powershell
mvn spring-boot:run
```

API base URL:

```text
http://localhost:8080/api
```

Swagger UI:

```text
http://localhost:8080/api/swagger-ui.html
```

## Demo Users

| Username | Password | Role |
| --- | --- | --- |
| customer1 | Password@123 | CUSTOMER |
| support1 | Password@123 | SUPPORT |
| admin1 | Password@123 | ADMIN |

## Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "customer1",
  "password": "Password@123"
}
```

Use the returned token as:

```http
Authorization: Bearer <token>
```

## Security Notes

- Replace `bank.security.jwt-secret` with a strong secret from a vault or environment variable.
- Use PostgreSQL, Oracle, or another enterprise RDBMS outside local development.
- Add MFA, device binding, transaction signing, and audit export before production use.
- Keep the service behind TLS, API gateway rate limits, WAF controls, and centralized monitoring.

## Tests And Reports

Run the complete verification build:

```powershell
mvn clean verify
```

Generated reports:

```text
target/surefire-reports
target/site/jacoco/index.html
target/site/jacoco/jacoco.xml
```

SonarQube uses `target/site/jacoco/jacoco.xml` for coverage and `target/surefire-reports` for test results.

Run SonarQube analysis after starting your SonarQube server:

```powershell
mvn clean verify sonar:sonar -Dsonar.token=<your-token>
```

If SonarQube is not running on `http://localhost:9000`, override the URL:

```powershell
mvn clean verify sonar:sonar -Dsonar.host.url=<sonarqube-url> -Dsonar.token=<your-token>
```

## Docker

Docker Desktop instructions are available in:

```text
DOCKER.md
```

Quick start:

```powershell
mvn clean package
docker compose build
docker compose up -d
```
