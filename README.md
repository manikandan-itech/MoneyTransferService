# MoneyTransferService

A Spring Boot service for transferring money between accounts. It manages users and accounts, records payments, and converts currencies using live exchange rates from External Provider

## Tech stack

- Java 17
- Spring Boot 4.2 (Web MVC, Data JPA, Validation, Actuator)
- Hibernate 7 with H2 (in-memory by default)
- Resilience4j circuit breaker for the exchange rate provider
- Lombok
- JUnit 6 and Spring Boot Test for integration tests
- Maven

## Prerequisites

- JDK 17
- Maven (or the included `./mvnw` wrapper)
- Docker (optional, for running the container)
- Lombok support in your IDE (annotation processing enabled)

## Run locally

```bash
mvnw.cmd clean test
mvnw.cmd spring-boot:run
mvnw.cmd clean package -DskipTests
```

The application starts on <http://localhost:8080>.

## Run the tests

```bash
./mvnw clean test
```

Integration tests live in `com.moneytransferservice.IT` and use an in-memory H2 database.

## Configuration

Main settings in `src/main/resources/application.properties` (or `application.yml`):

```properties
spring.jpa.hibernate.ddl-auto=none
spring.sql.init.mode=always
```


