# FinTrack API — Architecture Documentation

## System Overview

The FinTrack Expense Splitting API is built on a **layered, domain-driven architecture** designed for fintech compliance, security, and scalability. The system processes financial transactions and shared expenses with proper authorization, audit trails, and balance tracking.

## Layered Architecture

```
┌─────────────────────────────────────────────────────────────┐
│  Presentation Layer (REST Controllers)                      │
│  - TransactionController                                    │
│  - ExpenseSplittingController                              │
│  - Validates input, delegates to service, returns DTOs     │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│  Application Service Layer                                  │
│  - TransactionService (CRUD, authorization)                │
│  - ExpenseSplittingService (complex business logic)         │
│  - Coordinates repositories, enforces business rules        │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│  Data Access Layer (Spring Data JPA Repositories)           │
│  - TransactionRepository                                    │
│  - SharedExpenseRepository                                  │
│  - SharedExpenseParticipantRepository                       │
│  - Abstracts ORM, provides database queries                 │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│  Domain Model Layer (JPA Entities)                          │
│  - Transaction                                              │
│  - SharedExpense, SharedExpenseParticipant                  │
│  - Constraints, relationships, lifecycle hooks              │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│  Persistence Layer (H2 Database)                            │
│  - In-memory relational database (for dev/test)             │
│  - Production: replace with PostgreSQL/MySQL                │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Example: Create Shared Expense

```
1. HTTP Request
   POST /api/v1/expenses
   Header: X-User-ID: 1
   Body: { description: "Dinner", totalAmount: 120, splitType: "EQUAL", 
           participants: [{userId: 1}, {userId: 2}, {userId: 3}] }
   
2. Controller (ExpenseSplittingController)
   - Receives CreateSharedExpenseDTO
   - Validates @Valid annotations
   - Calls expenseSplittingService.createSharedExpense(userId, dto)
   
3. Service Layer (ExpenseSplittingService)
   - Validates business rules (≥2 participants, split math)
   - Calculates shares (EQUAL: 120/3 = $40 each)
   - Calls repository to save expense & participants
   - Returns SharedExpenseResponseDTO
   
4. Repository Layer (SharedExpenseRepository)
   - Calls transactionRepository.save(expense)
   - JPA persists to H2 database with @PrePersist hook
   - Sets createdAt, updatedAt timestamps
   
5. Database (H2)
   - INSERT INTO shared_expenses
   - INSERT INTO shared_expense_participants (3 rows)
   
6. Response
   HTTP 201 Created
   Body: SharedExpenseResponseDTO with id, participants, amounts
```

## Key Design Decisions

### 1. **BigDecimal for Currency Amounts**
**Why**: Floating-point arithmetic (Double) causes precision errors in fintech. $1.01 + $1.01 ≠ $2.02 in IEEE 754.  
**Trade-off**: BigDecimal is slower but guarantees decimal accuracy. Non-negotiable in fintech.

### 2. **Soft Deletes (deletedAt Timestamp)**
**Why**: Financial records must never be destroyed; audit trails are regulatory requirements.  
**Trade-off**: Queries must always filter `WHERE deletedAt IS NULL`, adding complexity. But enables regulatory compliance and fraud investigation.

### 3. **User-Based Authorization in Service Layer**
**Why**: Authorization checks (users can only access their own data) belong in business logic, not just HTTP.  
**Trade-off**: Requires userId parameter in most methods. Mitigated by Spring Security integration (future sprint).

### 4. **In-Memory H2 Database**
**Why**: Fast, self-contained, no external dependencies for dev/test. Perfect for assessment/demo.  
**Trade-off**: Not suitable for production. Migrate to PostgreSQL for persistence and concurrent access.

### 5. **Transactional Boundaries at Service Level**
**Why**: @Transactional ensures atomic operations (create expense + add participants = all-or-nothing).  
**Trade-off**: Adds Spring framework coupling. Alternative: manual transaction management (more verbose).

## Authorization & Security

**Current** (Assessment Phase):
- Users authenticated via `X-User-ID` header
- Services validate ownership before returning data
- Error responses don't leak internal details

**Recommended for Production**:
- Integrate Spring Security with JWT tokens
- Use `@PreAuthorize` on controller methods
- Add OAuth2 for third-party integrations
- Implement role-based access control (RBAC)

## Data Relationships

### Transaction Entity
```
Transaction (1) ────> (1) User
  - id: Long
  - userId: Long (foreign key → User, implicit)
  - description: String
  - amount: BigDecimal
  - type: String (EXPENSE, INCOME, etc.)
  - status: String (COMPLETED, PENDING, etc.)
  - createdAt: LocalDateTime (immutable)
  - updatedAt: LocalDateTime (auto-updated)
  - deletedAt: LocalDateTime (soft delete marker)
```

### Shared Expense Entities
```
SharedExpense (1) ────────────────────> (N) SharedExpenseParticipant
  - id: Long                                  - id: Long
  - creatorId: Long (User)                   - userId: Long (User)
  - description: String                      - shareAmount: BigDecimal
  - totalAmount: BigDecimal                  - sharedExpenseId: Long (FK)
  - splitType: String (EQUAL, CUSTOM)
  - participants: List<SharedExpenseParticipant> (cascade delete)
  - status: String (ACTIVE, SETTLED, CANCELLED)
  - createdAt, updatedAt, deletedAt
```

## Balance Calculation Algorithm

**Concept**: For each pair of users, compute net balance across all shared expenses they participated in.

**Algorithm**:
1. Fetch all shared expenses involving the user
2. For each expense:
   - Find user's share amount
   - For each other participant:
     - Calculate: `balance = userShare - participantShare`
     - If positive: other person owes user
     - If negative: user owes other person
3. Aggregate balances by user ID across all expenses
4. Return list of non-zero balances

**Example**:
```
User1 in Expense A ($100 split 2 ways):
  - User1 share: $50
  - User2 share: $50
  - Balance: User2 balance = 50 - 50 = 0

User1 in Expense B ($90 split 2 ways):
  - User1 share: $45
  - User2 share: $45
  - Balance: User2 balance = 45 - 45 = 0

Net balance between User1 & User2: 0 + 0 = $0 (square)
```

## Scalability Considerations

### Current Bottleneck: Balance Calculation
- **Complexity**: O(n × m) where n = expenses, m = participants per expense
- **Impact**: With 100K expenses, getPendingBalances() might take 1-2 seconds
- **Mitigation**: Add database-level aggregation or cache

### Optimization Strategies
1. **Materialized Views**: Pre-compute balances hourly
2. **Graph Database**: Store balance graph (faster lookups)
3. **Settlement Ledger**: Maintain running balance ledger (event-sourcing pattern)

## Error Handling Strategy

**Exception Hierarchy**:
```
RuntimeException
├── InvalidExpenseSplitException (split validation)
├── SharedExpenseNotFoundException (404)
├── InvalidTransactionException (generic validation)
├── TransactionNotFoundException (404)
└── UnauthorizedAccessException (403)
```

**Controller Exception Mapping**:
- `ValidationException` → 400 Bad Request
- `NotFoundException` → 404 Not Found
- `UnauthorizedAccessException` → 403 Forbidden
- `Exception` (catch-all) → 500 Internal Server Error

## Testing Strategy

**Unit Tests** (Mockito + JUnit 5):
- Service layer: 100% of critical paths
- Repository: Mocked (integration tests separate)
- Controllers: Not tested (integration tests needed)

**Integration Tests** (Spring Boot Test + H2):
- Recommended for follow-up: test full request flow with MockMvc
- Test authorization with multiple users
- Verify database persistence

**Test Coverage Target**: 80%+ for core business logic

## Compliance & Audit Trail

### Fintech Requirements Addressed
✓ **Data Integrity**: BigDecimal precision, @Transactional boundaries  
✓ **Audit Trail**: createdAt, updatedAt, deletedAt timestamps on all records  
✓ **Authorization**: Users can only access their own data  
✓ **Logging**: Structured logs with userId, expenseId context  
✓ **Error Handling**: Specific exceptions, no internal details in responses  

### Not Yet Addressed (Production Requirements)
✗ Encryption at rest (recommend AES-256)  
✗ Encryption in transit (HTTPS/TLS)  
✗ Rate limiting / DDoS protection  
✗ Two-factor authentication (2FA)  
✗ Compliance logging to audit system  
✗ PII masking in logs  

---

**Document Version**: 1.0  
**Last Updated**: August 2026  
**Architecture Owner**: FinTrack Backend Team
