# Running With Docker Desktop

This guide explains how to run the banking backend locally using Docker Desktop.

## Prerequisites

- Docker Desktop is installed and running.
- Maven is installed locally.
- Java 21 is available locally.

## 1. Build The JAR

From the project root:

```powershell
& 'C:\Users\admin\workspace\apache-maven-3.9.16\bin\mvn.cmd' clean package
```

This creates:

```text
target/bank-security-backend-0.0.1-SNAPSHOT.jar
```

## 2. Build The Docker Image

```powershell
docker compose build
```

Image name:

```text
enterprise-bank/security-backend:local
```

## 3. Run The Container

```powershell
docker compose up -d
```

The API will run at:

```text
http://localhost:8080/api
```

Health check:

```text
http://localhost:8080/api/actuator/health
```

Swagger UI:

```text
http://localhost:8080/api/swagger-ui.html
```

## 4. Check Container Status

```powershell
docker compose ps
```

View logs:

```powershell
docker compose logs -f
```

## 5. Login Test

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/auth/login" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"username":"customer1","password":"Password@123"}'
```

## 6. Stop The Application

```powershell
docker compose down
```

## Configuration

The Docker Compose file sets these environment variables:

| Variable | Purpose |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Uses the Docker profile |
| `BANK_SECURITY_JWT_SECRET` | JWT signing secret |
| `BANK_SECURITY_JWT_EXPIRATION_MINUTES` | Token lifetime |
| `BANK_CORS_ALLOWED_ORIGINS` | Allowed frontend origins |
| `JAVA_OPTS` | JVM memory options |

## Important Production Notes

- Replace the Docker JWT secret before any real deployment.
- Do not use H2 for production banking workloads.
- Use PostgreSQL, Oracle, SQL Server, or another approved production database.
- Run behind HTTPS, an API gateway, rate limits, centralized logging, and monitoring.
