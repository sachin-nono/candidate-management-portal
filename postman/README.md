# Postman API Testing

## Setup

Import the Candidate Management Portal collection into Postman.

Import the local environment, if provided, or create an environment with the following variable:

| Variable | Value |
|---|---|
| baseUrl | http://localhost:8080 |

Select the local environment before sending requests.

## Healthy Database Testing

Ensure Spring Boot and MySQL are running.

Execute the Health & Monitoring folder.

Expected results:

- Application Health: HTTP 200, status UP.
- Database Health: HTTP 200, status UP.
- All seven assertions pass.

## Database Failure Testing

Perform this test only in an authorized local development environment.

Keep Spring Boot running and temporarily stop MySQL.

Execute the Failure & Recovery Testing folder.

Expected results:

- Application Health: HTTP 503, status DOWN.
- Database Health: HTTP 503, status DOWN.
- All seven failure-scenario assertions pass.

## Database Recovery Testing

Restart MySQL without restarting Spring Boot.

Execute the Health & Monitoring folder again.

Both endpoints should return HTTP 200, and all seven healthy-scenario assertions should pass.
