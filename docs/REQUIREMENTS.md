
# Candidate Management Portal

## 1. Project Overview

The Candidate Management Portal is a backend application
that allows users to manage candidate information.

The application will expose REST APIs and use MySQL
for persistent storage.

## 2. Functional Requirements

### Candidate Management
- Create a candidate.
- Retrieve candidate details.
- Retrieve all candidates.
- Update candidate information.
- Delete a candidate.

### Search
- Search candidates by name.
- Search candidates by email.
- Search candidates by skills.
- Search candidates by current company.

### Filtering
- Filter by location.
- Filter by experience.
- Filter by recruitment status.
- Support multiple filters simultaneously.

### Validation and Exception Handling
- Validate incoming requests.
- Reject invalid or missing mandatory fields.
- Handle duplicate email addresses.
- Handle candidate not found scenarios.
- Handle unexpected application exceptions.
- Handle NullPointerException safely.

### Persistence
- Use MySQL as the database.
- Persist candidate information.
- Maintain creation and modification timestamps.

### Automated Testing
- Use JUnit 5.
- Use Mockito.
- Test business logic.
- Test success and failure scenarios.

## 3. Candidate Attributes

- id
- firstName
- lastName
- email
- phone
- skills
- experienceYears
- currentCompany
- location
- status
- createdAt
- updatedAt

## 4. Non-Functional Requirements

- Maintainable code.
- Scalable architecture.
- Secure API access.
- Appropriate logging.
- Consistent error responses.
- API documentation.
- Automated test coverage.

## 5. Technology Stack

- Java 25
- Spring Boot
- Maven
- Spring Data JPA
- Hibernate
- MySQL 8.4
- Spring Security
- JUnit 5
- Mockito
- Postman
- Git
- Spring Boot Actuator
- Version-controlled SQL scripts
- Testcontainers

## 6. Application Architecture

- Backend-only application.
- RESTful API architecture.
- MySQL for persistent storage.
- Postman for API testing.
- Layered architecture:
    - Controller
    - Service
    - Repository
    - Entity

## 7. Health Monitoring

- Application health endpoint.
- Liveness probe.
- Readiness probe.
- Database connectivity monitoring.
- Secure management endpoints.