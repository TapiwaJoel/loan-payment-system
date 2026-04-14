# Loan Payment System

A Spring Boot REST API for managing loans and processing payments.

## Features

- Create and retrieve loans
- Process payments towards loans
- Automatic loan settlement when fully paid
- Payment validation (prevents overpayment)
- RESTful API with OpenAPI/Swagger documentation
- H2 in-memory database
- Comprehensive test coverage (unit and integration tests)

## Prerequisites

- Java 17 or higher
- Gradle 7.x or higher (or use the included Gradle Wrapper)

## Quick Start

### Build the Application

```bash
# On macOS/Linux
./gradlew clean build

# On Windows
gradlew.bat clean build
```

### Run the Application

```bash
# Using Gradle
./gradlew bootRun

# Or using the JAR file
java -jar build/libs/loan-payment-system-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:8080**

### Run Tests

```bash
./gradlew test
```

Test report: `build/reports/tests/test/index.html`

## API Documentation

**Swagger UI (Interactive Documentation):**
- http://localhost:8080/swagger-ui.html

**OpenAPI Specification:**
- http://localhost:8080/v3/api-docs

**H2 Database Console:**
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:loandb`
- Username: `sa`
- Password: *(leave empty)*

## Testing the API

**Swagger UI (Recommended):**
Use the interactive Swagger UI at http://localhost:8080/swagger-ui.html to test all endpoints with the "Try it out" feature.

**Postman Collection:**
Import `postman_collection.json` from the project root into Postman for pre-configured requests with test examples.

**cURL Examples:**
```bash
# 1. Create a loan
curl -X POST http://localhost:8080/loans \
  -H "Content-Type: application/json" \
  -d '{"loanAmount": 10000.00, "term": 12}'

# 2. Get loan details
curl -X GET http://localhost:8080/loans/1

# 3. Process a payment
curl -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -d '{"loanId": 1, "paymentAmount": 5000.00}'
```

## Technology Stack

- **Java 17**
- **Spring Boot 3.3.0**
  - Spring Data JPA
  - Spring Web
  - Spring Validation
- **SpringDoc OpenAPI** - Swagger UI
- **H2 Database** - In-memory database
- **Lombok** - Reduce boilerplate
- **JUnit 5 & Mockito** - Testing
- **Gradle 8.10.2** - Build tool

## Project Structure

The application follows a domain-driven structure with clear separation between Loan and Payment domains:

```
src/main/java/com/bancx/loanpaymentsystem/
├── loan/              # Loan domain (controller, service, repository, model, dto)
├── payment/           # Payment domain (controller, service, repository, model, dto)
└── exception/         # Global exception handling
```

## Notes

- Uses in-memory H2 database (data is lost on restart)
- SQL queries are logged to console
- All monetary values use `BigDecimal` for precision
- Includes unit tests, integration tests, and end-to-end tests

## License

Created as part of the Radix Tech Assessment.
