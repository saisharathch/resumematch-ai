# Sprint 1 — Engineering foundation

Goal: preserve the working Spring Boot MVP while creating a regression safety net and a modular architecture.

## Increment 1 — Baseline
- Verify repository layout and existing APIs.
- Add automated Maven verify on pull requests and manual dispatch. Hosted CI may consume free plan minutes; no deployment or paid AI calls.
- Add HTTP contract tests for upload, DOCX export, validation and claim audit using synthetic inputs.
- Keep main unchanged until review and successful tests.

## Next increments
1. Extract document parsing/export into a dedicated service; then scan scoring and persistence.
2. Introduce a React/TypeScript frontend while retaining API contracts.
3. Add PostgreSQL/Flyway and migration checks without deleting existing SQLite data.
4. Add Docker Compose, consistent API errors and OpenAPI documentation.

## Definition of done
- Maven clean verify passes on Java 21.
- Existing API contracts are preserved or explicitly migrated.
- Changes reviewed before merging.
- No credentials, personal resumes or local databases committed.
- AI draft claims require review; scores are estimates, not employer screening decisions.

## Local validation
Run `mvn clean verify` at the repository root, then `mvn spring-boot:run`.
Open localhost:8000 and use synthetic sample data.
The current application is loopback-only and must not be publicly exposed before security controls are added.
