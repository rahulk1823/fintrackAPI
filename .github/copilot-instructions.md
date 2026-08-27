# GitHub Copilot Project Instructions — FinTrack API

## Technology Stack
- **Language**: Java 21
- **Framework**: Spring Boot (REST API)
- **Database**: H2 (in-memory, auto-reset for tests)
- **ORM**: Spring Data JPA (Hibernate)
- **Build Tool**: Maven
- **Testing**: JUnit 5 + Mockito + Spring Boot Test
- **Security**: Spring Security
---

## Architecture Conventions
- **Layered Architecture**:
  - `entity` → `repository` → `service` → `controller`
  - DTOs for request/response objects
  - Validation with `javax.validation` annotations
- **Repositories**: Always extend `JpaRepository` or `CrudRepository`
- **Services**: Contain business logic only, no direct DB calls
- **Controllers**: REST endpoints, delegate to services, return DTOs
- **Error Handling**: Use `@ControllerAdvice` with custom exceptions

---

## Coding Standards
- **Naming**:
  - Classes: `PascalCase`
  - Methods/variables: `camelCase`
- **Logging**:
  - Use SLF4J (`LoggerFactory.getLogger`)
  - Structured messages with context (e.g., `userId`, `transactionId`)
- **Validation**:
  - Use `@Valid` and Bean Validation (`@NotNull`, `@Positive`, etc.)
- **Documentation**:
  - Javadoc for all public classes and methods
  - Clear description of parameters, return values, and exceptions

---

## Security Rules
- **Authorization**:
  - Users can only access their own transactions/expenses
  - Enforce ownership checks in services
- **Authentication**:
  - JWT-based authentication for API endpoints
- **Input Validation**:
  - Reject invalid or incomplete requests
  - Prevent injection attacks (no raw SQL, no string concatenation in queries)

---

## Testing Expectations
- **Unit Tests**:
  - Services tested with JUnit 5 + Mockito
- **Integration Tests**:
  - Controllers tested with Spring Boot Test + MockMvc
  - Use H2 in-memory DB for clean state per test run
- **Coverage**:
  - Minimum 80% coverage required
- **Edge Cases**:
  - Validate incorrect splits, unauthorized access, and single participant expenses

---

## Security & Compliance
- **Sensitive Data**:
  - Never log sensitive information (passwords, tokens)
- **Error Messages**:
  - Do not expose internal details in API responses
- **Transactions**:
  - Use JPA transactional boundaries (`@Transactional`) where needed

---

## Copilot Usage Guidelines
- Always generate code following this layered architecture
- Prefer JPA/Hibernate over raw SQL
- Include validation annotations in entities and DTOs
- Generate tests alongside features
- Use meaningful commit messages in Conventional Commits format
