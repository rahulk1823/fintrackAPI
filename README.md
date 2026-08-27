# FinTrack API — Expense Splitting Feature

A Spring Boot REST API for managing shared expenses and tracking financial balances between users. Built with fintech compliance, security, and scalability in mind.

## Technology Stack

### Core Framework
- **Java 21** — Latest LTS version with modern language features
- **Spring Boot 4.1.1** — Web framework for REST API development
- **Spring Data JPA** — ORM abstraction with Hibernate

### Database
- **H2** (development/testing) — In-memory relational database for fast iteration
- **Recommended for production**: PostgreSQL 14+ (high availability, ACID compliance)

### Testing
- **JUnit 5** — Modern testing framework
- **Mockito** — Mock object framework for unit tests
- **Spring Boot Test** — Integration testing support

### Security & Validation
- **Spring Security** — Authentication/authorization framework (to be fully integrated)
- **Jakarta Bean Validation** — Input validation annotations (`@NotNull`, `@Positive`, etc.)
- **BigDecimal** — Precision arithmetic for currency amounts (no Double)

### Build & Dependency Management
- **Maven 3.8+** — Build automation and dependency resolution
- **Maven Wrapper** — Ensures consistent Maven version across environments

### Logging & Observability
- **SLF4J** — Simple Logging Facade for Java
- **Logback** — Structured logging backend (via Spring Boot auto-configuration)

### Documentation
- **Project Standards**: [.github/copilot-instructions.md](.github/copilot-instructions.md)
- **Architecture**: [ARCHITECTURE.md](ARCHITECTURE.md)
- **Code Review Notes**: [REVIEW.md](REVIEW.md)
- **Prompt Engineering**: [PROMPTS.md](PROMPTS.md)
- **Tool Strategy**: [TOOL_STRATEGY.md](TOOL_STRATEGY.md)

---

## Project Structure

```
fintrackAPI/
├── .github/
│   └── copilot-instructions.md          # Project standards for Copilot
├── src/
│   ├── main/java/com/fintrack/fintrackAPI/
│   │   ├── transactions/                # Transaction CRUD module
│   │   │   ├── Transaction.java         # Entity (remediated from AI generation)
│   │   │   ├── TransactionRepository.java
│   │   │   ├── TransactionService.java
│   │   │   ├── controller/
│   │   │   │   └── TransactionController.java
│   │   │   ├── dto/                     # Data transfer objects
│   │   │   │   ├── TransactionCreateDTO.java
│   │   │   │   └── TransactionResponseDTO.java
│   │   │   └── exception/               # Custom exceptions
│   │   │       ├── InvalidTransactionException.java
│   │   │       ├── TransactionNotFoundException.java
│   │   │       └── UnauthorizedAccessException.java
│   │   ├── expenses/                    # Expense Splitting feature (NEW)
│   │   │   ├── SharedExpense.java
│   │   │   ├── SharedExpenseParticipant.java
│   │   │   ├── SharedExpenseRepository.java
│   │   │   ├── SharedExpenseParticipantRepository.java
│   │   │   ├── ExpenseSplittingService.java
│   │   │   ├── controller/
│   │   │   │   └── ExpenseSplittingController.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateSharedExpenseDTO.java
│   │   │   │   ├── SharedExpenseResponseDTO.java
│   │   │   │   ├── ParticipantShareDTO.java
│   │   │   │   └── BalanceDTO.java
│   │   │   └── exception/
│   │   │       ├── InvalidExpenseSplitException.java
│   │   │       └── SharedExpenseNotFoundException.java
│   │   ├── common/
│   │   │   └── handler/
│   │   │       ├── GlobalExceptionHandler.java  # Unified error handling
│   │   │       └── ErrorResponse.java           # Standard error format
│   │   └── FintrackApiApplication.java
│   ├── main/resources/
│   │   └── application.properties
│   └── test/java/
│       └── com/fintrack/fintrackAPI/
│           ├── transactions/
│           │   └── TransactionServiceTest.java
│           └── expenses/
│               └── ExpenseSplittingServiceTest.java
├── pom.xml
├── mvnw                                 # Maven wrapper (Windows)
├── mvnw.cmd                             # Maven wrapper (Unix)
├── ARCHITECTURE.md                      # System design documentation
├── REVIEW.md                            # AI-generated code review
├── PROMPTS.md                           # Prompt engineering documentation
├── PR_DESCRIPTION.md                    # Pull request details
├── TOOL_STRATEGY.md                     # Tool usage reflection
└── README.md                            # This file
```

---

## Quick Start

### Prerequisites
- **Java 21** or higher
- **Maven 3.8+** (or use `mvnw` wrapper included)

### Running the Application

```bash
# Using Maven wrapper (recommended)
./mvnw spring-boot:run

# Or with Maven installed globally
mvn spring-boot:run
```

The API will start on `http://localhost:8080`

### Running Tests

```bash
./mvnw test
```

---

## API Endpoints

### Transactions Module

**Create a transaction**
```
POST /api/v1/transactions
Header: X-User-ID: 1
Body: { 
  "description": "Coffee",
  "amount": 5.50,
  "type": "EXPENSE"
}
Response: 201 Created
```

**Get user's transactions**
```
GET /api/v1/transactions?page=0&size=20
Header: X-User-ID: 1
Response: 200 OK (paginated list)
```

**Get a transaction**
```
GET /api/v1/transactions/123
Header: X-User-ID: 1
Response: 200 OK
```

**Delete all transactions**
```
DELETE /api/v1/transactions
Header: X-User-ID: 1
Response: 204 No Content
```

### Expense Splitting Module

**Create a shared expense**
```
POST /api/v1/expenses
Header: X-User-ID: 1
Body: {
  "description": "Dinner at restaurant",
  "totalAmount": 120.00,
  "splitType": "EQUAL",
  "participants": [
    { "userId": 1 },
    { "userId": 2 },
    { "userId": 3 }
  ]
}
Response: 201 Created
```

**Get user's shared expenses**
```
GET /api/v1/expenses?page=0&size=20
Header: X-User-ID: 1
Response: 200 OK (paginated list)
```

**Get pending balances**
```
GET /api/v1/expenses/balances
Header: X-User-ID: 1
Response: 200 OK
Body: [
  { "userId": 2, "amount": 20.00, "type": "YOU_OWE" },
  { "userId": 3, "amount": 40.00, "type": "OWES_YOU" }
]
```

---

## Key Features

### ✓ Implemented
- **Transaction CRUD** — Create, read, paginate, soft-delete transactions
- **Shared Expense Creation** — Equal or custom splits among 2+ participants
- **Balance Calculation** — Net settlement amounts between users
- **Authorization** — Users can only access their own data
- **Error Handling** — Specific exceptions, no data leakage
- **Logging** — Structured logs with context (userId, expenseId)
- **Validation** — Input validation, business logic constraints
- **Soft Deletes** — Records marked deleted, never hard-deleted (compliance)
- **Unit Tests** — 8 test cases covering happy path, edge cases, security

### ⚠ To Do (Next Sprints)
- Spring Security integration (JWT tokens, OAuth2)
- Integration tests with MockMvc
- Settlement/payment marking API
- Database migration scripts (Flyway)
- Performance optimization (balance calculation caching)
- Two-factor authentication
- Rate limiting / DDoS protection
- Encryption at rest and in transit

---

## Code Review & Remediation

The Transaction module was initially generated by an AI tool without review. This PR includes:

1. **REVIEW.md** — Comprehensive code audit identifying 11 issues (security, architecture, type safety)
2. **Remediated Code** — Transaction module rewritten to production standards:
   - Fixed: `Double` → `BigDecimal` (precision)
   - Added: Proper layered architecture (controller/service/repository/entity)
   - Added: DTOs for request/response contracts
   - Added: Authorization checks (users can only access their own data)
   - Added: Error handling with specific exception types
   - Added: Structured logging
   - Added: Pagination support

---

## Testing

### Unit Test Coverage

**ExpenseSplittingServiceTest** (6 test cases):
1. Equal split among 3 participants
2. Custom split with valid amounts
3. Custom split with invalid amounts (validation failure)
4. Net balance calculation with multiple expenses
5. Edge case: single participant expense
6. Unauthorized access attempt

**TransactionServiceTest** (6+ test cases):
1. Create transaction successfully
2. Create with invalid user ID
3. Get transactions (authorized)
4. Get transactions (unauthorized)
5. Get single transaction
6. Transaction not found
7. Delete all transactions

### Running Tests
```bash
./mvnw test
./mvnw test -Dtest=ExpenseSplittingServiceTest
./mvnw test -Dtest=TransactionServiceTest
```

---

## Development Practices

### Coding Standards
Enforce via `.github/copilot-instructions.md`:
- Classes: `PascalCase`
- Methods/variables: `camelCase`
- All public methods documented with Javadoc
- Use SLF4J for logging with context (userId, transactionId)
- Validation: `@NotNull`, `@Positive`, `@NotBlank` on inputs
- Use `BigDecimal` for money, never `Double`

### Commit Convention
Follows Conventional Commits format:
```
feat(expenses): implement balance calculation for shared expenses
fix(transactions): use BigDecimal instead of Double for currency
docs: update ARCHITECTURE.md with layered design
test: add 6 unit tests for ExpenseSplittingService
```

### Pull Request Process
1. Ensure all tests pass: `./mvnw test`
2. Check code follows standards (see .github/copilot-instructions.md)
3. Create PR with AI disclosure (which Copilot features used, % AI vs. human code)
4. Address peer review comments before merging
5. Squash commits if needed (meaningful commit history preferred)

---

## Security Considerations

### Current Implementation
- Users authenticated via `X-User-ID` header (assessment phase only)
- Authorization checks in service layer (users can only access their own data)
- Specific error messages (no internal details leaked)
- Soft deletes preserve audit trail
- Input validation prevents injection attacks

### Production Readiness Checklist
- [ ] Replace `X-User-ID` header with Spring Security (JWT / OAuth2)
- [ ] Add `@PreAuthorize` on all sensitive endpoints
- [ ] Implement encryption at rest (AES-256)
- [ ] Enforce HTTPS/TLS for all endpoints
- [ ] Add rate limiting
- [ ] Implement 2FA for sensitive operations
- [ ] Mask PII in logs
- [ ] Add DDoS protection
- [ ] Conduct security audit
- [ ] Implement compliance logging to audit system

---

## Documentation

- **[ARCHITECTURE.md](ARCHITECTURE.md)** — System design, data flow, scalability
- **[REVIEW.md](REVIEW.md)** — AI code review (11 issues found and fixed)
- **[PROMPTS.md](PROMPTS.md)** — Prompt engineering, techniques used, corrections made
- **[PR_DESCRIPTION.md](PR_DESCRIPTION.md)** — Feature summary, AI disclosure, peer review
- **[TOOL_STRATEGY.md](TOOL_STRATEGY.md)** — Copilot usage log, limitations, scenarios

---

## License

Proprietary — FinTrack Fintech

---

## Support

For questions or issues, contact the FinTrack Backend Team.

---

**Version**: 1.0.0  
**Last Updated**: August 2026  
**Status**: Assessment Complete, Ready for Production Review
