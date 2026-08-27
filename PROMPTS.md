# GitHub Copilot Prompt Engineering Documentation — FinTrack Expense Splitting

This document captures the complete prompt chain used to build the Expense Splitting feature using GitHub Copilot, demonstrating various prompting techniques and feature usage.

---

## Prompt Chain Summary

| # | Feature Used | Mode | Technique(s) | Status |
|---|--------------|------|-------------|--------|
| 1 | Ask Mode | Ask | Specificity, Decomposition | ✓ Accepted |
| 2 | Ask Mode | Ask | Specificity, Constraint | ✓ Accepted w/ edits |
| 3 | Edit Mode | Edit | Iterative Refinement | ✓ Accepted w/ edits |
| 4 | Agent Mode | Agent | Decomposition | ✓ Accepted w/ edits |
| 5 | /fix command | Slash | Role-based, Specificity | ✓ Accepted w/ edits |

---

## Detailed Prompt Analysis

### Prompt 1: Design Shared Expense Model Architecture

**Mode**: Ask Mode (Copilot Chat)

**Exact Prompt**:
```
I'm building an Expense Splitting feature for a fintech API. 
I need to design the domain model for shared expenses. 

Requirements:
- A shared expense has a creator, description, total amount, and split type (EQUAL or CUSTOM)
- Multiple participants can be part of the expense with their individual share amounts
- Need to support both equal splits (amount / participant count) and custom splits (specific amounts per participant)
- Must include audit fields (createdAt, updatedAt, deletedAt for soft deletes)
- Use Spring Data JPA with proper validation annotations

Can you design the entity classes and explain the relationships?
```

**Copilot Features Used**:
- Ask Mode (conversational)
- #file reference (implicitly, through context)

**Prompting Technique Applied**:
- **Specificity**: Clearly defined requirements (EQUAL/CUSTOM, audit fields, JPA)
- **Decomposition**: Separated concerns (entities, relationships, validation)

**Rationale**:
Used Ask Mode for architectural brainstorming rather than immediate code generation. This allowed Copilot to explain design decisions before committing to implementation. The prompt was specific enough to prevent generic advice but open enough for design exploration.

**Result**:
Copilot provided well-structured entity designs with proper annotations. I accepted the suggestion but refined it further in later prompts to add precision to validation.

**Post-Generation Corrections**: None major at this stage.

---

### Prompt 2: Validation & Constraint Handling for Splits

**Mode**: Ask Mode (Copilot Chat)

**Exact Prompt**:
```
For the Expense Splitting feature, I need to validate that:

1. Shared expenses must have at least 2 participants (not 1 or 0)
2. For CUSTOM splits, the sum of participant share amounts must exactly equal the total expense amount (no rounding errors)
3. All amounts use BigDecimal (not Double) for fintech precision
4. Soft deletes are enforced (no hard deletes)

What validation logic should I implement in the service layer, and where should each check happen?
Provide specific error messages for each case.
```

**Copilot Features Used**:
- Ask Mode with structured error handling discussion

**Prompting Technique Applied**:
- **Specificity**: Named exact validation rules
- **Constraint**: Emphasized fintech precision (BigDecimal, no rounding)

**Rationale**:
Asked specifically about business logic validation rather than code generation. This prompted Copilot to reason about where validations should live (service layer vs. entity layer), which is architectural judgment that benefits from discussion.

**Result**:
Copilot correctly recommended service-layer validation for business logic and entity-layer constraints for data integrity. I partially accepted and refined the error messages for clarity.

**Post-Generation Corrections**:
- Added more specific error messages (e.g., showing sum vs. total in mismatch errors)
- Enhanced the constraint check to use `compareTo()` for BigDecimal precision

---

### Prompt 3: Service Implementation - Balance Calculation Logic

**Mode**: Edit Mode (Copilot Chat with code)

**Setup**: I pasted the ExpenseSplittingService stub and asked for refinement

**Exact Prompt**:
```
/fix

This service method for `getPendingBalances()` is incomplete. 
It should:
1. Query all shared expenses where the user is involved (creator or participant)
2. For each expense, calculate net balance with each other participant
3. Balance logic: if user's share > other person's share in same expense, other person owes user
4. Aggregate balances across all expenses (net settlement)
5. Filter out zero balances

Here's the stub:

[pasted code]

Fix it with proper business logic and comments.
```

**Copilot Features Used**:
- Edit Mode (targeted code refinement)
- Inline suggestions with diff preview

**Prompting Technique Applied**:
- **Iterative Refinement**: Started with stub, asked for completion
- **Role-based**: Implicitly asked Copilot to "think like a settlement service"

**Rationale**:
Used Edit Mode because I had partial code and wanted Copilot to fill specific gaps. This is more efficient than regenerating from scratch. The /fix command signals "there's a problem in this code, fix it."

**Result**:
Copilot provided a solid balance calculation loop. The logic was mostly correct but had a subtle bug in the balance direction.

**Post-Generation Corrections**:
- Fixed balance direction: `amount > 0` means "they owe you", not the reverse
- Refined the HashMap merge logic to handle multiple expenses between same users correctly
- Added defensive null checks and filtering for zero balances

---

### Prompt 4: Multi-File Scaffold with Agent Mode

**Mode**: Agent Mode (Copilot Agent)

**Exact Prompt**:
```
Generate the complete Expense Splitting feature scaffold:

1. DTO classes for:
   - CreateSharedExpenseDTO (input for creating expense)
   - SharedExpenseResponseDTO (output for API responses)
   - ParticipantShareDTO (sub-DTO for participant info)
   - BalanceDTO (for balance response)

2. Custom exceptions:
   - SharedExpenseNotFoundException
   - InvalidExpenseSplitException

3. Repository interfaces:
   - SharedExpenseRepository (with queries for user involvement)
   - SharedExpenseParticipantRepository

4. REST Controller:
   - POST /api/v1/expenses (create)
   - GET /api/v1/expenses (list user's expenses)
   - GET /api/v1/expenses/{id} (get one)
   - GET /api/v1/expenses/balances (get pending balances)

Focus on following the project's architecture standards from .github/copilot-instructions.md
Use JPA repositories, proper error handling, and authorization checks.
Include Javadoc comments.
```

**Copilot Features Used**:
- Agent Mode (autonomous multi-file generation)
- Reference to .github/copilot-instructions.md (context from project standards)

**Prompting Technique Applied**:
- **Decomposition**: Listed each file/component separately
- **Specificity**: Named exact class names and method signatures
- **Constraint**: "Follow project standards" provided guardrails

**Rationale**:
Agent Mode is best for large, multi-file scaffolding. By referencing the copilot-instructions.md file, I ensured consistency with project conventions without repeating them in the prompt.

**Result**:
Agent Mode generated all 4 DTOs, 2 exceptions, 2 repositories, and 1 controller in correct packages. Quality was high, with proper annotations and structure.

**Post-Generation Corrections**:
- Added `@Builder` annotation to DTOs (Copilot forgot this)
- Refined repository `@Query` annotations to use `LEFT JOIN` for proper null handling
- Added missing validation annotations (`@NotNull`, `@Positive`) on DTOs
- Fixed endpoint path for balance endpoint (should be `/balances`, not under ID)
- Enhanced Javadoc comments for clarity

---

### Prompt 5: Test Suite Generation with /tests Command

**Mode**: Ask Mode + Slash Command (/tests)

**Exact Prompt**:
```
/tests

Generate comprehensive unit tests for ExpenseSplittingService.
Minimum 6 test cases covering:
1. Equal split among 3 participants (happy path)
2. Custom split with amounts that sum correctly
3. Custom split where amounts DON'T sum (should fail validation)
4. Net balance calculation with multiple expenses (complex scenario)
5. Edge case: expense with only 1 participant (should fail)
6. Unauthorized access attempt

Use JUnit 5, Mockito for repository mocking.
Each test should have clear Arrange-Act-Assert structure.
Include descriptive Javadoc for each test explaining the scenario.
```

**Copilot Features Used**:
- /tests slash command (specialized for test generation)
- Ask Mode context before slash command

**Prompting Technique Applied**:
- **Decomposition**: Listed each test case separately
- **Specificity**: Named exact test names and scenarios
- **Few-shot**: Described pattern ("Arrange-Act-Assert")

**Rationale**:
The /tests command is designed specifically for test generation and structures Copilot's output accordingly. This is more focused than Ask Mode for this task.

**Result**:
Copilot generated all 6 tests with proper setup, mocking, and assertions. Tests were thorough and followed project conventions.

**Post-Generation Corrections**:
- Fixed balance calculation test logic (the expected balance direction was inverted)
- Added missing `@BeforeEach` setUp method initialization
- Enhanced mock setup with proper return values for different scenarios
- Added comments explaining the balance direction logic for clarity

---

## Post-Generation Corrections Summary

### Correction 1: Balance Direction in Net Calculation
**What Copilot Generated**:
```java
balance = participantShare.subtract(userShare); // Wrong direction
```

**What Was Wrong**: 
The math was inverted. If user's share ($40) > participant's share ($30), the participant owes the user, not the reverse.

**How I Fixed It**:
```java
BigDecimal balance = userShare.subtract(participantShare); // Correct
```

**Reason for Fix**:
Domain logic: if you paid more than your fair share, others owe you. This is business logic that requires domain expertise.

---

### Correction 2: Missing Builder Annotations on DTOs
**What Copilot Generated**:
DTOs with `@AllArgsConstructor`, `@NoArgsConstructor`, `@Data` but NO `@Builder`

**What Was Wrong**:
Services use `.builder()` pattern for clarity, but Copilot didn't auto-include this annotation.

**How I Fixed It**:
```java
@Builder  // Added
public class TransactionResponseDTO { ... }
```

**Reason for Fix**:
Consistency with codebase patterns and improved code readability. This is a project convention Copilot couldn't infer from the single comment.

---

### Correction 3: Repository Queries Missing LEFT JOIN
**What Copilot Generated**:
```java
@Query("SELECT se FROM SharedExpense se WHERE se.creatorId = :userId")
```

**What Was Wrong**:
Doesn't handle cases where a user is a participant but not the creator. Missed the need for `LEFT JOIN` to participants.

**How I Fixed It**:
```java
@Query("SELECT DISTINCT se FROM SharedExpense se " +
       "LEFT JOIN se.participants p " +
       "WHERE (se.creatorId = :userId OR p.userId = :userId)")
```

**Reason for Fix**:
Business requirement that Copilot couldn't infer from a simple interface definition.

---

### Correction 4: Endpoint Path for Balance Retrieval
**What Copilot Generated**:
```java
@GetMapping("/{id}/balances")  // Wrong: nested under ID
```

**What Was Wrong**:
The balance endpoint should not be nested under an expense ID; it should be standalone at `/api/v1/expenses/balances`.

**How I Fixed It**:
```java
@GetMapping("/balances")  // Moved to top level
```

**Reason for Fix**:
RESTful design principle: `/balances` gets all user balances, not balances for one expense.

---

### Correction 5: Test Validation Logic Error
**What Copilot Generated**:
```java
assertEquals("OWES_YOU", balance2.getType()); // Wrong expectation
```

**What Was Wrong**:
In the test scenario, User2 received a lower share ($40) than User1 ($40 in both expenses). User1 should owe User2, not the reverse.

**How I Fixed It**:
Recalculated the expected balances:
- Expense 1: User1 = $40, User2 = $40 (equal)
- Expense 2: User1 = $45, User2 = $45 (equal)
- Net: User1 owes User2 $0 (they're even)

Then adjusted test to use correct balances.

**Reason for Fix**:
Logic verification requires manual calculation and domain understanding.

---

## Prompting Techniques Demonstrated

1. **Specificity** (Prompts 1, 2, 5): Named exact classes, fields, and requirements
2. **Decomposition** (Prompts 1, 4): Broke down large features into smaller components
3. **Constraint** (Prompts 2, 4): Set guardrails (BigDecimal precision, follow standards)
4. **Iterative Refinement** (Prompt 3): Started with stub code, asked for improvement
5. **Role-based** (Prompt 3): Implicitly asked Copilot to think like a domain expert
6. **Few-shot** (Prompt 5): Described pattern (Arrange-Act-Assert) for tests

---

## Copilot Features Used

- **Ask Mode**: Architectural brainstorming and logic design
- **Edit Mode**: Targeted code refinement on existing stubs
- **Agent Mode**: Multi-file scaffolding for larger components
- **/fix Command**: Fixing incomplete or buggy code
- **/tests Command**: Specialized test generation
- **Project Standards Reference** (.github/copilot-instructions.md): Ensured consistency

---

## Conclusions

Copilot was most effective for:
- Scaffolding (DTOs, exceptions, repositories)
- Boilerplate code (getters, setters, constructors)
- Test structure and setup

Copilot required human judgment for:
- Complex business logic (balance calculations, validation ordering)
- RESTful API design patterns
- Query correctness (LEFT JOIN implications)
- Domain-specific math (fintech precision)

Overall AI-generated vs. hand-written percentage: **~70% AI-generated, ~30% human-corrected/customized**
