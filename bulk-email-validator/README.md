# Bulk Email Validator API

A Spring Boot service providing single and bulk email validation with basic rate limiting and job tracking.

## Project Structure
```
bulk-email-validator/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── emailvalidator/
│       │           ├── EmailValidatorApplication.java
│       │           ├── BulkEmailValidatorApplication.java
│       │           ├── controller/
│       │           │   └── EmailValidatorController.java
│       │           ├── service/
│       │           │   ├── EmailValidationService.java
│       │           │   ├── BulkValidationService.java
│       │           │   └── RateLimitService.java
│       │           └── model/
│       │               ├── ValidationRequest.java
│       │               ├── ValidationResult.java
│       │               └── BulkValidationResponse.java
│       └── resources/
│           ├── application.properties
│           └── disposable_domains.txt
├── pom.xml
└── README.md
```

## Endpoints
Base path: `/api/v1`

- POST `/validate`
  - Header: `X-API-Key: <api-key>`
  - Body: `{ "email": "user@example.com" }`
  - Response: `ValidationResult`

- POST `/bulk/validate`
  - Header: `X-API-Key: <api-key>`
  - Body: `{ "emails": ["a@x.com", "b@y.com"] }`
  - Response (202): `{ jobId, status, message }`

- GET `/bulk/status/{jobId}`
  - Header: `X-API-Key: <api-key>`
  - Response: `BulkValidationResponse`

- GET `/usage`
  - Header: `X-API-Key: <api-key>`
  - Response: `{ remaining, apiKey }`

## Rate Limiting
- Demo keys: `free_demo_key`, `pro_demo_key`, `business_demo_key`
- Daily limits per tier:
  - FREE: 1000
  - PRO: 50000
  - BUSINESS: 250000
- Bulk requests are discounted: cost = max(1, emails.size / 10)

## Configuration
`src/main/resources/application.properties` contains server port, context path and CORS configuration suitable for RapidAPI testing.

## Notes
- Disposable domain list is loaded from `src/main/resources/disposable_domains.txt`.
- MX record validation uses Java's built-in JNDI DNS lookup.
- This repository includes two main classes for convenience. Use `EmailValidatorApplication` when running.
