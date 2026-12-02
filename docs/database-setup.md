# Database Setup

## 1. Overview

The Candidate Management Portal uses MySQL as its relational database, Spring Data JPA for persistence, Hibernate as its ORM implementation, and HikariCP for JDBC connection pooling.

## 2. Local Development Environment

| Component | Version |
|---|---|
| Java | 25 |
| MySQL Server | 9.6.0 |
| MySQL Connector/J | 26.10.0 |
| Hibernate ORM | 7.4.15 |
| Spring Data JPA | 4.2.0 |
| HikariCP | 7.1.0 |

MySQL Server 9.6.0 is the currently tested local development version. The originally planned MySQL 8.4 LTS version remains a production deployment consideration.

## 3. Database Configuration

- Host: 127.0.0.1
- Port: 3306
- Development database: candidate_management
- Test database: candidate_management_test

## 4. Create Databases

Execute the following SQL using an authorized MySQL administrator account.

```sql
CREATE DATABASE candidate_management;
CREATE DATABASE candidate_management_test;
```

These are initial setup commands intended for a fresh environment.

## 5. Database Users and Permissions

### Application User

```sql
CREATE USER 'candidate_app'@'localhost'
IDENTIFIED BY RANDOM PASSWORD;

GRANT SELECT, INSERT, UPDATE, DELETE
ON candidate_management.*
TO 'candidate_app'@'localhost';
```

### Migration User

```sql
CREATE USER 'candidate_migrator'@'localhost'
IDENTIFIED BY RANDOM PASSWORD;

GRANT SELECT, INSERT, UPDATE, DELETE,
      CREATE, ALTER, DROP, INDEX, REFERENCES
ON candidate_management.*
TO 'candidate_migrator'@'localhost';
```

The migration account is reserved for future Flyway integration.

### Test User

```sql
CREATE USER 'candidate_test'@'localhost'
IDENTIFIED BY RANDOM PASSWORD;

GRANT SELECT, INSERT, UPDATE, DELETE
ON candidate_management_test.*
TO 'candidate_test'@'localhost';
```

## 6. Application Environment Variables

| Variable | Description |
|---|---|
| DB_USERNAME | Application database username |
| DB_PASSWORD | Application database password |

Default JDBC URL:

```text
jdbc:mysql://127.0.0.1:3306/candidate_management
```

For local development, configure DB_USERNAME and DB_PASSWORD in a non-shared IntelliJ IDEA Run configuration.

## 7. Connection Pool Configuration

| Property | Development value |
|---|---|
| Pool name | CandidateManagementPool |
| Maximum pool size | 10 |
| Minimum idle connections | 2 |
| Connection timeout | 30000 ms |
| Idle timeout | 600000 ms |
| Maximum lifetime | 1800000 ms |

These values are initial development settings and must be evaluated before production deployment.

## 8.  Health Monitoring

The following endpoints are available:

| Method | Endpoint |
|---|---|
| GET | /actuator/health |
| GET | /actuator/health/db |

Expected healthy response: HTTP 200 with status UP.

Expected database outage response: HTTP 503 with status DOWN.

Only the health management endpoint is exposed over HTTP. Detailed health information is disabled.
