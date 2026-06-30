# Tools Used In This Project

This document explains the main tools, frameworks, libraries, and Maven plugins used in the Enterprise Bank Security Backend project.

## Java 21

Java is the programming language used to build the backend application.

This project uses Java 21 because it is a modern long-term-support version with strong performance, security updates, and good support in Spring Boot 3.

Used for:

- Backend application code
- Domain models
- Controllers and services
- Test code

## Spring Boot

Spring Boot is the main application framework.

It reduces boilerplate configuration and provides production-ready defaults for creating REST APIs, connecting to databases, configuring security, and running the application as a standalone service.

Used for:

- Starting the application
- Auto-configuring Spring components
- Managing dependencies through the Spring Boot parent POM
- Running embedded Tomcat

Main class:

```text
src/main/java/com/enterprisebank/api/BankSecurityBackendApplication.java
```

## Spring Web

Spring Web provides REST API support.

It allows the project to expose HTTP endpoints using controllers such as:

- `/auth/login`
- `/accounts`
- `/accounts/{accountId}/deposit`
- `/accounts/{accountId}/withdraw`
- `/loans`
- `/credit-cards`
- `/support/tickets`

Used for:

- REST controllers
- JSON request and response handling
- HTTP status responses

Maven dependency:

```xml
spring-boot-starter-web
```

## Spring Security

Spring Security protects the application APIs.

In this project, it is used to make the backend stateless and secure with JWT authentication. Users must log in first, then pass a bearer token to access protected endpoints.

Used for:

- Login authentication
- Password verification
- Role-based access control
- Protecting customer, support, and admin endpoints
- Stateless security configuration

Example roles:

- `CUSTOMER`
- `SUPPORT`
- `ADMIN`

Maven dependency:

```xml
spring-boot-starter-security
```

## JWT / JJWT

JWT means JSON Web Token.

After login, the backend generates a JWT token. The frontend or API client sends this token in the `Authorization` header for future requests.

Example:

```http
Authorization: Bearer <token>
```

This project uses the JJWT library to create and validate JWT tokens.

Used for:

- Creating access tokens
- Reading the username from a token
- Validating token expiry and signature
- Keeping the backend stateless

Maven dependencies:

```xml
jjwt-api
jjwt-impl
jjwt-jackson
```

## Spring Data JPA

Spring Data JPA handles database access.

It allows the project to define repository interfaces instead of writing repetitive database code manually.

Used for:

- Saving and reading users
- Saving and reading bank accounts
- Recording transactions
- Managing loan applications
- Managing credit card applications
- Managing support tickets

Example repository:

```text
src/main/java/com/enterprisebank/api/account/BankAccountRepository.java
```

Maven dependency:

```xml
spring-boot-starter-data-jpa
```

## Hibernate

Hibernate is the JPA implementation used by Spring Boot.

It maps Java entity classes to database tables.

Used for:

- Entity mapping
- Table generation in local development
- Database persistence

Example entities:

- `AppUser`
- `BankAccount`
- `AccountTransaction`
- `LoanApplication`
- `CardApplication`
- `SupportTicket`

Hibernate is included through:

```xml
spring-boot-starter-data-jpa
```

## H2 Database

H2 is an in-memory database used for local development and testing.

It lets the application run without installing PostgreSQL, Oracle, MySQL, or another external database.

Used for:

- Local development
- Integration tests
- Demo seed data

H2 console:

```text
http://localhost:8080/api/h2-console
```

Maven dependency:

```xml
com.h2database:h2
```

Production note:

H2 should not be used as the production database for an enterprise banking application. Use an enterprise database such as PostgreSQL, Oracle, SQL Server, or another approved banking database.

## Bean Validation

Bean Validation checks incoming request data before business logic runs.

Used for:

- Required fields
- Minimum and maximum values
- Maximum text length
- Valid deposit and withdrawal amounts

Example validations:

```java
@NotNull
@DecimalMin("0.01")
@Size(max = 200)
```

Maven dependency:

```xml
spring-boot-starter-validation
```

## Spring Boot Actuator

Actuator provides operational endpoints for monitoring the application.

Used for:

- Health checks
- Application metrics
- Basic runtime visibility

Example endpoint:

```text
http://localhost:8080/api/actuator/health
```

Maven dependency:

```xml
spring-boot-starter-actuator
```

## Springdoc OpenAPI / Swagger UI

Springdoc generates OpenAPI documentation for the REST APIs.

Swagger UI gives a browser-based interface where developers can inspect and test API endpoints.

Used for:

- API documentation
- Developer testing
- Request and response visibility

Swagger UI URL:

```text
http://localhost:8080/api/swagger-ui.html
```

Maven dependency:

```xml
springdoc-openapi-starter-webmvc-ui
```

## Maven

Maven is the build and dependency management tool.

It downloads dependencies, compiles the project, runs tests, packages the application, and runs reporting plugins.

Common commands:

```powershell
mvn clean verify
mvn spring-boot:run
mvn clean verify sonar:sonar
```

Main Maven file:

```text
pom.xml
```

## Spring Boot Maven Plugin

This plugin packages the application as an executable Spring Boot JAR.

Used for:

- Building runnable application artifacts
- Repackaging the JAR with dependencies
- Supporting `mvn spring-boot:run`

Maven plugin:

```xml
spring-boot-maven-plugin
```

## Maven Surefire Plugin

Surefire is Maven's standard test runner for unit and integration-style tests that run during the Maven `test` phase.

In this project, Surefire runs the Spring Boot tests and writes test result reports.

Used for:

- Running JUnit tests
- Producing test result XML files
- Providing test results to SonarQube

Generated report directory:

```text
target/surefire-reports
```

Example generated files:

```text
TEST-com.enterprisebank.api.BankApiIntegrationTests.xml
TEST-com.enterprisebank.api.BankSecurityBackendApplicationTests.xml
```

Maven plugin:

```xml
maven-surefire-plugin
```

## JUnit 5

JUnit 5 is the testing framework.

Used for:

- Defining test classes
- Defining test methods with `@Test`
- Running application smoke tests and API integration tests

Example test files:

```text
src/test/java/com/enterprisebank/api/BankSecurityBackendApplicationTests.java
src/test/java/com/enterprisebank/api/BankApiIntegrationTests.java
```

JUnit is included through:

```xml
spring-boot-starter-test
```

## Spring Boot Test

Spring Boot Test provides testing support for Spring Boot applications.

Used for:

- Loading the full application context
- Testing controllers, services, repositories, security, and database integration together
- Running realistic backend tests

Example annotations:

```java
@SpringBootTest
@AutoConfigureMockMvc
```

Maven dependency:

```xml
spring-boot-starter-test
```

## MockMvc

MockMvc is a Spring testing tool for testing REST APIs without starting a real HTTP server.

It sends mock HTTP requests directly into the Spring MVC layer.

Used for testing:

- Login
- Account viewing
- Deposits
- Withdrawals
- Loans
- Credit cards
- Customer support tickets
- Authentication and authorization rules

Example:

```java
mockMvc.perform(get("/accounts").header("Authorization", bearer(token)))
        .andExpect(status().isOk());
```

MockMvc is included through:

```xml
spring-boot-starter-test
```

## Spring Security Test

Spring Security Test provides utilities for testing secured applications.

In this project, it supports security-aware tests with the Spring testing stack.

Used for:

- Testing protected endpoints
- Verifying unauthorized and forbidden responses
- Testing role-based behavior

Maven dependency:

```xml
spring-security-test
```

## JaCoCo

JaCoCo is a Java code coverage tool.

It measures which lines, methods, branches, and instructions were executed by tests.

Used for:

- Measuring test coverage
- Generating HTML, CSV, and XML coverage reports
- Enforcing a minimum coverage threshold
- Sending coverage data to SonarQube

Generated reports:

```text
target/site/jacoco/index.html
target/site/jacoco/jacoco.csv
target/site/jacoco/jacoco.xml
```

SonarQube uses:

```text
target/site/jacoco/jacoco.xml
```

Maven plugin:

```xml
jacoco-maven-plugin
```

Configured coverage gate:

```text
60% instruction coverage minimum
```

## SonarQube

SonarQube is a code quality and security analysis platform.

It reads source code, test reports, and coverage reports to show code quality metrics.

Used for:

- Code quality scanning
- Security hotspot detection
- Bug and code smell detection
- Test result reporting
- Coverage reporting

Configured report paths:

```text
target/surefire-reports
target/site/jacoco/jacoco.xml
```

Run analysis:

```powershell
mvn clean verify sonar:sonar -Dsonar.token=<your-token>
```

If SonarQube is not running locally:

```powershell
mvn clean verify sonar:sonar -Dsonar.host.url=<sonarqube-url> -Dsonar.token=<your-token>
```

Maven plugin:

```xml
sonar-maven-plugin
```

## Jackson

Jackson handles JSON serialization and deserialization.

It converts Java objects to JSON responses and JSON request bodies to Java DTOs.

Used for:

- API request parsing
- API response generation
- JWT JSON support through `jjwt-jackson`
- Reading JSON responses in tests

Jackson is included through Spring Boot Web and JJWT Jackson dependencies.

## BCrypt Password Encoder

BCrypt is used to hash user passwords.

Plain text passwords are never stored directly. The seed users are created with BCrypt-hashed passwords.

Used for:

- Secure password hashing
- Login password verification

Configured in:

```text
src/main/java/com/enterprisebank/api/config/SecurityConfig.java
```

## Maven Build Lifecycle Used Here

The main command used for verification is:

```powershell
mvn clean verify
```

What it does:

1. `clean` removes the old `target` build folder.
2. `compile` compiles main Java code.
3. `test` runs tests through Surefire.
4. `package` builds the application JAR.
5. `verify` generates JaCoCo reports and checks the coverage threshold.

## Report Summary

After running:

```powershell
mvn clean verify
```

Important output locations are:

| Report | Tool | Location |
| --- | --- | --- |
| Test results | Surefire | `target/surefire-reports` |
| Coverage HTML | JaCoCo | `target/site/jacoco/index.html` |
| Coverage XML | JaCoCo | `target/site/jacoco/jacoco.xml` |
| Application JAR | Spring Boot Maven Plugin | `target/bank-security-backend-0.0.1-SNAPSHOT.jar` |

## Tool Relationship

The tools work together like this:

```text
Maven
  -> compiles Java code
  -> runs JUnit tests using Surefire
  -> tests APIs using Spring Boot Test and MockMvc
  -> measures coverage using JaCoCo
  -> packages the Spring Boot application
  -> sends results to SonarQube using the Sonar Maven plugin
```

In simple terms:

- Spring Boot builds and runs the backend.
- Spring Security protects the backend.
- JPA and H2 handle data for local development and tests.
- JUnit, MockMvc, and Surefire run tests.
- JaCoCo measures test coverage.
- SonarQube reads test and coverage reports for quality analysis.
