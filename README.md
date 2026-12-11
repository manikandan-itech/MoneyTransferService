# MoneyTransferService

A Spring Boot service for transferring money between accounts. It manages users and accounts, records payments, and converts currencies using live exchange rates from External Provider

## Technical Details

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


## Run locally

```bash
mvnw.cmd clean test
mvnw.cmd spring-boot:run
mvnw.cmd clean package -DskipTests
```

The application starts on <http://localhost:8080>.
Swagger UI : http://localhost:8080/swagger-ui/index.html


## Run the tests

```bash
./mvnw clean test
```


OutofScope:

- No Authentication or authorization
- 

