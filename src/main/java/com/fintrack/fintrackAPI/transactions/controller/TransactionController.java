package com.fintrack.fintrackAPI.transactions.controller;

import com.fintrack.fintrackAPI.transactions.TransactionService;
import com.fintrack.fintrackAPI.transactions.dto.TransactionCreateDTO;
import com.fintrack.fintrackAPI.transactions.dto.TransactionResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Transaction endpoints
 * 
 * Provides CRUD operations on transactions with authorization checks.
 * All endpoints require a userId header or JWT token (to be implemented).
 */
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {
    
    private final TransactionService transactionService;
    
    /**
     * Create a new transaction
     * 
     * @param dto The transaction creation request
     * @param userId The ID of the authenticated user (from JWT token)
     * @return The created transaction
     */
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @Valid @RequestBody TransactionCreateDTO dto,
            @RequestHeader("X-User-ID") Long userId) {
        log.info("POST /api/v1/transactions - Creating transaction for userId={}", userId);
        TransactionResponseDTO created = transactionService.create(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Get all transactions for the authenticated user
     * 
     * @param userId The ID of the authenticated user
     * @param pageable Pagination parameters (page, size, sort)
     * @return Page of transactions
     */
    @GetMapping
    public ResponseEntity<Page<TransactionResponseDTO>> getUserTransactions(
            @RequestHeader("X-User-ID") Long userId,
            Pageable pageable) {
        log.info("GET /api/v1/transactions - Fetching transactions for userId={}, page={}, size={}", 
            userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<TransactionResponseDTO> transactions = transactionService.getByUser(userId, userId, pageable);
        return ResponseEntity.ok(transactions);
    }
    
    /**
     * Get a single transaction by ID
     * 
     * @param id The transaction ID
     * @param userId The ID of the authenticated user
     * @return The transaction
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> getTransaction(
            @PathVariable Long id,
            @RequestHeader("X-User-ID") Long userId) {
        log.info("GET /api/v1/transactions/{} - Fetching transaction for userId={}", id, userId);
        TransactionResponseDTO transaction = transactionService.getById(id, userId);
        return ResponseEntity.ok(transaction);
    }
    
    /**
     * Delete all transactions for the authenticated user
     * 
     * WARNING: This operation cannot be undone.
     * 
     * @param userId The ID of the authenticated user
     * @return No content response
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteAllTransactions(
            @RequestHeader("X-User-ID") Long userId) {
        log.warn("DELETE /api/v1/transactions - Deleting all transactions for userId={}", userId);
        transactionService.deleteAll(userId, userId);
        return ResponseEntity.noContent().build();
    }
}
