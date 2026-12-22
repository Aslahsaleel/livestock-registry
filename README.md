
# Livestock Registry Mini-Service

A RESTful backend application for managing farmers, livestock
registrations, and animal vaccination records.

Built using Java 21, Spring Boot, Spring Data JPA, and H2 Database,
with a layered architecture, request validation, centralized
exception handling, Swagger documentation, and automated testing.

## Features

- Farmer registration and management
- Farmer status management
- Livestock registration and retrieval
- Unique mobile number and animal tag validation
- Dynamic animal filtering and pagination
- Animal vaccination recording and history
- Business rule enforcement
- Centralized REST API exception handling
- Automatic sample data initialization
- Interactive Swagger API documentation
- Automated unit and integration testing

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Programming language |
| Spring Boot 3.5.8 | Application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| H2 Database | In-memory relational database |
| Jakarta Bean Validation | Request validation |
| SpringDoc OpenAPI | API documentation |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Mockito | Service layer unit testing |
| MockMvc | REST API integration testing |
| Git | Version control |

## Application Architecture

The application follows a layered architecture with clear
separation of responsibilities.

```text
Client / Swagger UI
        |
        v
REST Controller
        |
        v
Service Layer
        |
        v
Repository Layer
        |
        v
H2 Database
```

### Controller Layer

Handles HTTP requests, validates incoming request bodies,
and returns appropriate HTTP responses.

### Service Layer

Implements business logic, validation rules, transaction
management, and application workflows.

### Repository Layer

Handles database operations using Spring Data JPA.

### DTO Layer

Separates API request and response models from database entities.

### Mapper Layer

Converts entities into response DTOs and request DTOs into
entities.

### Exception Handling Layer

Provides centralized handling of validation errors,
resource conflicts, missing resources, and business rule
violations.

## Project Structure

```text
livestock-registry/
├── src/
│   ├── main/
│   │   ├── java/com/livestock/registry/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── LivestockRegistryApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/livestock/registry/
│           ├── controller/
│           │   └── LivestockControllerTest.java
│           ├── service/
│           │   ├── AnimalServiceTest.java
│           │   ├── FarmerServiceTest.java
│           │   └── VaccinationServiceTest.java
│           └── LivestockRegistryApplicationTests.java
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Database Design

The application contains three primary entities:

- Farmer
- Animal
- Vaccination

### Entity Relationships

```mermaid
erDiagram
    FARMER ||--o{ ANIMAL : owns
    ANIMAL ||--o{ VACCINATION : receives
```

A farmer can own multiple animals.

An animal belongs to one farmer and can have multiple
vaccination records.

## Business Rules

### Farmer Management

- Farmer mobile numbers must be unique.
- Mobile numbers must contain 10 digits and start with 6-9.
- Newly registered farmers have ACTIVE status.
- A farmer owning ALIVE animals cannot be deactivated.

### Animal Management

- Animal tag numbers must be unique.
- Animal tag numbers must contain exactly 12 digits.
- Animals must belong to an existing farmer.
- Animals can only be registered to active farmers.
- Animal dates of birth cannot be in the future.
- Newly registered animals have ALIVE status.

### Vaccination Management

- Vaccinations must belong to an existing animal.
- Vaccinations can only be recorded for ALIVE animals.
- Vaccination dates cannot be in the future.
- Vaccination dates cannot precede the animal's date of birth.
- The same vaccine cannot be recorded within the restricted 30-day interval.
- A next due date, when provided, must be later than the
  vaccination date.

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 21
- Git
- Internet connection for initial Maven dependency downloads

The project includes Maven Wrapper, so a separate Maven
installation is not required.

### Build the Application

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux or macOS:

```bash
./mvnw clean verify
```

### Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

The application starts on:

http://localhost:8080

### Run Using the Executable JAR

After building the application:

```bash
java -jar target/livestock-registry-0.0.1-SNAPSHOT.jar
```

## Swagger API Documentation

Swagger UI:

http://localhost:8080/swagger-ui.html

OpenAPI JSON:

http://localhost:8080/v3/api-docs

Swagger provides interactive API testing, endpoint descriptions,
request examples, and documented HTTP responses.

The OpenAPI configuration is centralized in `OpenApiConfig.java`.

Reusable error response definitions are registered as OpenAPI
components and referenced by controllers to reduce duplication
and maintain consistent API documentation.

Each endpoint documents its successful response and applicable
error responses.

Request and response media types are explicitly defined as
application/json where applicable.

## REST API Endpoints

Base URL:

http://localhost:8080/api/v1

### Farmer APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /farmers | Register a farmer |
| GET | /farmers | List farmers |
| GET | /farmers/{id} | Retrieve farmer by ID |
| PUT | /farmers/{id} | Update farmer details |
| PATCH | /farmers/{id}/status | Update farmer status |

### Animal APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /animals | Register an animal |
| GET | /animals | List and filter animals |
| GET | /animals/{id} | Retrieve animal by ID |

### Vaccination APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /animals/{id}/vaccinations | Record vaccination |
| GET | /animals/{id}/vaccinations | Retrieve vaccination history |

## Example API Requests

### Register a Farmer

POST /api/v1/farmers

```json
{
  "name": "Arun Kumar",
  "mobile": "9988776655",
  "village": "Rampur"
}
```

Expected HTTP status: 201 Created.

### Register an Animal

POST /api/v1/animals

```json
{
  "tagNumber": "100000000005",
  "species": "COW",
  "breed": "Gir",
  "gender": "FEMALE",
  "dateOfBirth": "2023-05-10",
  "farmerId": 1
}
```

Expected HTTP status: 201 Created.

### Record a Vaccination

POST /api/v1/animals/1/vaccinations

```json
{
  "vaccineName": "Rabies",
  "vaccinationDate": "2026-12-01",
  "nextDueDate": "2027-06-01",
  "administeredBy": "Dr. Sharma"
}
```

Expected HTTP status: 201 Created, provided the request
satisfies all business rules.

## Filtering and Pagination

The animal listing endpoint supports the following optional
query parameters:

| Parameter | Description |
|-----------|-------------|
| farmerId | Filter by farmer ID |
| species | Filter by animal species |
| status | Filter by animal status |
| page | Zero-based page number |
| size | Number of records per page |

Examples:

```text
GET /api/v1/animals?species=COW

GET /api/v1/animals?farmerId=1

GET /api/v1/animals?status=ALIVE

GET /api/v1/animals?page=0&size=2

GET /api/v1/animals?species=COW&page=0&size=10
```

Pagination defaults:

- Page: 0
- Size: 10
- Maximum page size: 100
- Default sorting: ID ascending

### Pagination Validation

Pagination parameters are validated declaratively using Jakarta
Bean Validation annotations.

- `@Min(0)` ensures that the page number is non-negative.
- `@Min(1)` ensures that the page size is at least 1.
- `@Max(100)` limits the maximum page size to 100.

Invalid pagination parameters return HTTP 400 Bad Request
with structured field-level validation errors.

Pagination and filtering are executed at the database level.

Animal filtering uses Spring Data JPA Specifications to combine
optional farmer, species, and status filters dynamically.


## HTTP Response Codes

| Status | Description |
|--------|-------------|
| 200 OK | Successful retrieval or update |
| 201 Created | Resource created successfully |
| 400 Bad Request | Invalid request or validation failure |
| 404 Not Found | Requested resource does not exist |
| 405 Method Not Allowed | Unsupported HTTP method |
| 406 Not Acceptable | Unsupported response media type |
| 409 Conflict | Duplicate resource or constraint conflict |
| 415 Unsupported Media Type | Unsupported request content type |
| 422 Unprocessable Entity | Business rule violation |
| 500 Internal Server Error | Unexpected server error |

### Structured Error Responses

API errors are handled centrally using `GlobalExceptionHandler`.

Validation errors include field-level error details.

Example HTTP 400 response:

```json
{
  "timestamp": "2026-12-22T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/farmers",
  "fieldErrors": [
    {
      "field": "page",
      "message": "Page must be non-negative"
    }
  ]
}
```

### HTTP 405 Method Not Allowed

Unsupported HTTP method responses identify the rejected method
and list the supported methods for the requested endpoint.

Example response for DELETE /api/v1/farmers:

```json
{
  "timestamp": "2026-12-22T10:15:30",
  "status": 405,
  "error": "Method Not Allowed",
  "message": "HTTP method DELETE is not supported. Supported methods: GET, POST",
  "path": "/api/v1/farmers"
}
```

The standard HTTP Allow header is preserved.

HTTP 406 responses may have an empty body when the requested
response media type cannot be produced.

Internal exception details and stack traces are not exposed
in API error responses.


## H2 Database Console

The application uses an in-memory H2 database.

Console URL:

http://localhost:8080/h2-console

Connection details:

| Property | Value |
|----------|-------|
| Driver | org.h2.Driver |
| JDBC URL | jdbc:h2:mem:livestockdb |
| Username | sa |
| Password | Leave empty |

Available tables:

- FARMERS
- ANIMALS
- VACCINATIONS

Example queries:

```sql
SELECT * FROM FARMERS;
SELECT * FROM ANIMALS;
SELECT * FROM VACCINATIONS;
```

Database records are temporary and are reset when the
application restarts.

## Sample Data

The application automatically initializes sample data
using a CommandLineRunner.

| Entity | Record Count |
|--------|--------------|
| Farmers | 2 |
| Animals | 4 |
| Vaccinations | 5 |

This allows the API to be tested immediately after startup
without manually creating initial records.

## Automated Testing

The project includes 82 automated tests covering service-layer
business rules, REST API behavior, database queries, persistence,
validation, and end-to-end application workflows.

### Test Technologies

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- Spring Data JPA Test
- TestEntityManager
- TestRestTemplate
- JdbcTemplate
- Embedded H2 Database
- AssertJ

### Testing Strategy

#### Service Unit Tests

Service-layer tests use JUnit 5 and Mockito to verify business
logic independently of the database and HTTP layer.

Coverage includes duplicate detection, resource lookup,
farmer status restrictions, animal registration rules,
and vaccination validation.

#### MockMvc Integration Tests

MockMvc tests load the Spring application context and verify
REST endpoints, request validation, response structures,
filtering, pagination, and HTTP status codes.

#### JPA Repository Tests

Repository tests use `@DataJpaTest` with an embedded H2 database.

They verify:

- Entity persistence and retrieval
- Database-level uniqueness constraints
- Farmer and animal relationships
- Derived repository queries
- Status-based filtering
- Dynamic JPA Specifications
- Database-level pagination
- Vaccination history ordering
- Case-insensitive vaccine matching
- Inclusive 30-day vaccination boundaries

Each repository test runs within a transaction that is
automatically rolled back after execution.

#### End-to-End HTTP Integration Tests

The `LivestockIntegrationTest` class uses
`@SpringBootTest(webEnvironment = RANDOM_PORT)` and
`TestRestTemplate` to send real HTTP requests to the running
embedded web server.

These tests exercise the complete application flow:

HTTP Client -> Controller -> Service -> Repository -> H2 Database

A separate in-memory database is used:

jdbc:h2:mem:livestock-integration-test

Database records are explicitly cleaned before each test
to ensure test isolation.

Repository queries and JdbcTemplate are used to verify
database persistence and foreign key relationships.

Coverage includes:

- Farmer registration and updates
- Duplicate farmer rejection
- Animal registration and ownership
- Inactive farmer restrictions
- Farmer deactivation rules
- Vaccination persistence and history
- Duplicate vaccination date boundaries
- Deceased animal vaccination restrictions
- Combined filtering and pagination
- Declarative pagination validation
- HTTP 405 responses and Allow headers
- HTTP 406 and HTTP 415 responses

### Test Results

| Test Class | Tests | Passed |
|------------|-------|--------|
| LivestockRegistryApplicationTests | 1 | 1 |
| FarmerServiceTest | 6 | 6 |
| AnimalServiceTest | 5 | 5 |
| VaccinationServiceTest | 5 | 5 |
| LivestockControllerTest | 20 | 20 |
| FarmerRepositoryTest | 8 | 8 |
| AnimalRepositoryTest | 10 | 10 |
| VaccinationRepositoryTest | 11 | 11 |
| LivestockIntegrationTest | 16 | 16 |
| **Total** | **82** | **82** |

### Test Distribution

| Test Category | Count |
|---------------|-------|
| Service unit tests | 16 |
| MockMvc integration tests | 20 |
| JPA repository tests | 29 |
| End-to-end HTTP integration tests | 16 |
| Application context test | 1 |
| **Total** | **82** |

### Latest Verified Build

```text
Tests run: 82
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

### Run All Tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux or macOS:

```bash
./mvnw test
```

### Run Repository Tests Individually

```powershell
.\mvnw.cmd "-Dtest=FarmerRepositoryTest" test
.\mvnw.cmd "-Dtest=AnimalRepositoryTest" test
.\mvnw.cmd "-Dtest=VaccinationRepositoryTest" test
```

### Run End-to-End Integration Tests

```powershell
.\mvnw.cmd "-Dtest=LivestockIntegrationTest" test
```

### Complete Build Verification

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux or macOS:

```bash
./mvnw clean verify
```

Test reports are generated in:

```text
target/surefire-reports/
```

### Declarative Pagination Validation

Jakarta Bean Validation annotations are used to validate
pagination parameters instead of manually throwing exceptions
inside controllers.

This keeps controllers focused on HTTP request handling
and delegates validation to the framework.

### Centralized OpenAPI Configuration

Common API error responses are defined once in OpenApiConfig
and referenced by individual controllers.

This reduces annotation duplication and improves documentation
consistency and maintainability.

### Database-Backed Testing

Repository tests verify actual SQL queries, database constraints,
entity relationships, and pagination using an embedded H2 database.

End-to-end HTTP integration tests verify the complete application
workflow and confirm that successful requests persist data
correctly while rejected requests do not create unwanted records.

## Current Limitations

- The H2 database does not provide persistent storage
  across application restarts.
- The application is intended for local development
  and technical assessment.
- Production authentication and authorization are not
  implemented.
- Automated tests cover selected scenarios rather than
  every possible execution path.

## Future Enhancements

- PostgreSQL or MySQL integration
- Spring Security and JWT authentication
- Role-based access control
- Database migrations using Flyway
- Docker containerization
- CI/CD pipeline
- Vaccination reminder notifications
- Application monitoring and observability

## Implementation Scope

### Completed - Tier 1

- All 10 mandatory REST API endpoints
- Business rules BR-1 through BR-7
- Request validation and centralized exception handling
- Declarative pagination parameter validation
- Database-level pagination and dynamic filtering
- Database-level uniqueness constraints
- Transaction management
- Centralized Swagger/OpenAPI response definitions
- Detailed HTTP 405 responses with supported methods
- H2 in-memory database
- Automatic sample data initialization
- 16 service unit tests
- 20 MockMvc integration tests
- 29 JPA repository tests
- 16 end-to-end HTTP integration tests
- 1 application context test
- 82 passing automated tests
- Successful clean Maven build verification

### Not Implemented

Tier 2 and Tier 3 features are intentionally excluded
from this submission to focus on a complete, maintainable,
and thoroughly tested Tier 1 implementation.

The following optional features are not implemented:

- Animal status updates
- Animal ownership transfer
- Due vaccination listing
- Database-level farmer summary
- Tier 3 stretch features

## Assumptions

- Pagination uses zero-based page numbering.
- The default page size is 10, with a maximum of 100.
- Records are sorted by ID in ascending order by default.
- Vaccine names are compared case-insensitively.
- Duplicate vaccination checking uses an inclusive
  30-day interval in both directions.
- H2 in-memory data is reset when the application restarts.
- Sample data is initialized automatically at startup.

## Code Review Improvements

The implementation was refined following technical review
feedback.

| Review Feedback | Improvement |
|-----------------|-------------|
| Missing repository tests | Added 29 database-backed JPA repository tests |
| Integration testing | Added 16 real HTTP end-to-end integration tests |
| Repeated Swagger annotations | Centralized reusable OpenAPI error responses |
| Generic HTTP 405 message | Included rejected and supported HTTP methods |
| Manual pagination checks | Replaced with declarative Bean Validation |

The automated test suite was expanded from 37 to 82 tests.

All 82 tests passed with zero failures, errors, or skipped tests
during clean Maven build verification.

The implementation remains within the original Tier 1 scope.

## Author

Aslah Saleel T

GitHub: https://github.com/Aslahsaleel

Developed as a Java Spring Boot backend technical assessment.
