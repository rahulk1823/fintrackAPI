package com.fintrack.fintrackAPI.expenses.controller;

import com.fintrack.fintrackAPI.expenses.ExpenseSplittingService;
import com.fintrack.fintrackAPI.expenses.dto.BalanceDTO;
import com.fintrack.fintrackAPI.expenses.dto.CreateSharedExpenseDTO;
import com.fintrack.fintrackAPI.expenses.dto.SharedExpenseResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Expense Splitting endpoints
 * 
 * Provides endpoints to create shared expenses and view pending balances.
 */
@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
@Slf4j
public class ExpenseSplittingController {
    
    private final ExpenseSplittingService expenseSplittingService;
    
    /**
     * Create a shared expense
     * 
     * @param userId The ID of the authenticated user (from JWT header)
     * @param dto The shared expense creation request
     * @return The created shared expense
     */
    @PostMapping
    public ResponseEntity<SharedExpenseResponseDTO> createExpense(
            @RequestHeader("X-User-ID") Long userId,
            @Valid @RequestBody CreateSharedExpenseDTO dto) {
        log.info("POST /api/v1/expenses - Creating shared expense for userId={}", userId);
        SharedExpenseResponseDTO created = expenseSplittingService.createSharedExpense(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Get all shared expenses for the authenticated user
     * 
     * @param userId The ID of the authenticated user
     * @param pageable Pagination parameters
     * @return Page of shared expenses
     */
    @GetMapping
    public ResponseEntity<Page<SharedExpenseResponseDTO>> getUserExpenses(
            @RequestHeader("X-User-ID") Long userId,
            Pageable pageable) {
        log.info("GET /api/v1/expenses - Fetching expenses for userId={}", userId);
        Page<SharedExpenseResponseDTO> expenses = expenseSplittingService.getUserExpenses(userId, pageable);
        return ResponseEntity.ok(expenses);
    }
    
    /**
     * Get a specific shared expense
     * 
     * @param id The expense ID
     * @param userId The ID of the authenticated user
     * @return The shared expense
     */
    @GetMapping("/{id}")
    public ResponseEntity<SharedExpenseResponseDTO> getExpense(
            @PathVariable Long id,
            @RequestHeader("X-User-ID") Long userId) {
        log.info("GET /api/v1/expenses/{} - Fetching expense for userId={}", id, userId);
        SharedExpenseResponseDTO expense = expenseSplittingService.getExpenseById(id, userId);
        return ResponseEntity.ok(expense);
    }
    
    /**
     * Get all pending balances for the authenticated user
     * 
     * Shows who owes the user and who the user owes, with net amounts.
     * 
     * @param userId The ID of the authenticated user
     * @return List of pending balances
     */
    @GetMapping("/balances")
    public ResponseEntity<List<BalanceDTO>> getPendingBalances(
            @RequestHeader("X-User-ID") Long userId) {
        log.info("GET /api/v1/expenses/balances - Fetching pending balances for userId={}", userId);
        List<BalanceDTO> balances = expenseSplittingService.getPendingBalances(userId);
        return ResponseEntity.ok(balances);
    }
}
