package com.fintrack.fintrackAPI.transactions;

import com.fintrack.fintrackAPI.transactions.dto.TransactionCreateDTO;
import com.fintrack.fintrackAPI.transactions.dto.TransactionResponseDTO;
import com.fintrack.fintrackAPI.transactions.exception.InvalidTransactionException;
import com.fintrack.fintrackAPI.transactions.exception.TransactionNotFoundException;
import com.fintrack.fintrackAPI.transactions.exception.UnauthorizedAccessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing transactions
 * 
 * Enforces authorization (users can only access their own transactions),
 * includes validation, error handling, and audit logging for fintech compliance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    
    /**
     * Create a new transaction for the current user
     * 
     * @param userId The ID of the user creating the transaction
     * @param dto The transaction details
     * @return The created transaction as a DTO
     * @throws InvalidTransactionException if the transaction data is invalid
     */
    @Transactional
    public TransactionResponseDTO create(Long userId, TransactionCreateDTO dto) {
        log.info("Creating transaction for userId={}, description={}, amount={}", userId, dto.getDescription(), dto.getAmount());
        
        if (userId == null || userId <= 0) {
            log.warn("Attempted to create transaction with invalid userId: {}", userId);
            throw new InvalidTransactionException("User ID must be a positive number");
        }
        
        try {
            Transaction transaction = Transaction.builder()
                .userId(userId)
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .type(dto.getType())
                .status("COMPLETED")
                .build();
            
            Transaction saved = transactionRepository.save(transaction);
            log.info("Transaction created successfully: id={}, userId={}, amount={}", saved.getId(), saved.getUserId(), saved.getAmount());
            
            return mapToDTO(saved);
        } catch (Exception e) {
            log.error("Failed to create transaction for userId={}: {}", userId, e.getMessage(), e);
            throw new InvalidTransactionException("Failed to create transaction: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all transactions for a user with pagination
     * 
     * @param userId The ID of the user
     * @param currentUserId The ID of the requesting user (for authorization)
     * @param pageable Pagination parameters
     * @return Page of transactions
     * @throws UnauthorizedAccessException if currentUserId != userId
     */
    @Transactional(readOnly = true)
    public Page<TransactionResponseDTO> getByUser(Long userId, Long currentUserId, Pageable pageable) {
        log.info("Fetching transactions for userId={}, requested by currentUserId={}", userId, currentUserId);
        
        // Authorization check: users can only access their own transactions
        if (!userId.equals(currentUserId)) {
            log.warn("SECURITY: Unauthorized access attempt. currentUserId={} attempted to access userId={}", currentUserId, userId);
            throw new UnauthorizedAccessException("You can only access your own transactions");
        }
        
        try {
            Page<Transaction> transactions = transactionRepository.findByUserIdAndNotDeleted(userId, pageable);
            log.debug("Retrieved {} transactions for userId={}", transactions.getSize(), userId);
            return transactions.map(this::mapToDTO);
        } catch (Exception e) {
            log.error("Failed to retrieve transactions for userId={}: {}", userId, e.getMessage(), e);
            throw new InvalidTransactionException("Failed to retrieve transactions: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get a single transaction by ID (with authorization)
     * 
     * @param transactionId The ID of the transaction
     * @param userId The ID of the requesting user (for authorization)
     * @return The transaction as a DTO
     * @throws TransactionNotFoundException if transaction not found
     * @throws UnauthorizedAccessException if user doesn't own the transaction
     */
    @Transactional(readOnly = true)
    public TransactionResponseDTO getById(Long transactionId, Long userId) {
        log.info("Fetching transaction id={} for userId={}", transactionId, userId);
        
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
            .orElseThrow(() -> {
                log.warn("SECURITY: Access denied or transaction not found. transactionId={}, userId={}", transactionId, userId);
                return new TransactionNotFoundException("Transaction not found or access denied");
            });
        
        return mapToDTO(transaction);
    }
    
    /**
     * Soft delete all transactions for a user (non-recoverable once completed)
     * 
     * WARNING: This operation cannot be undone. Transactions are marked as deleted but retained for audit.
     * 
     * @param userId The ID of the user
     * @param currentUserId The ID of the requesting user (for authorization)
     * @throws UnauthorizedAccessException if currentUserId != userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAll(Long userId, Long currentUserId) {
        log.warn("Attempting to delete all transactions for userId={}, requested by currentUserId={}", userId, currentUserId);
        
        // Authorization check
        if (!userId.equals(currentUserId)) {
            log.warn("SECURITY: Unauthorized delete attempt. currentUserId={} attempted to delete userId={}", currentUserId, userId);
            throw new UnauthorizedAccessException("You can only delete your own transactions");
        }
        
        try {
            List<Transaction> transactions = transactionRepository.findAllByUserIdAndNotDeleted(userId);
            log.info("Found {} transactions to soft-delete for userId={}", transactions.size(), userId);
            
            // Soft delete: mark with deletedAt timestamp instead of hard delete
            LocalDateTime deletedAt = LocalDateTime.now();
            transactionRepository.softDeleteByUserId(userId, deletedAt, deletedAt);
            
            log.info("Successfully soft-deleted all transactions for userId={}", userId);
        } catch (Exception e) {
            log.error("Failed to delete transactions for userId={}: {}", userId, e.getMessage(), e);
            throw new InvalidTransactionException("Failed to delete transactions: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map Transaction entity to TransactionResponseDTO
     */
    private TransactionResponseDTO mapToDTO(Transaction transaction) {
        return TransactionResponseDTO.builder()
            .id(transaction.getId())
            .userId(transaction.getUserId())
            .description(transaction.getDescription())
            .amount(transaction.getAmount())
            .type(transaction.getType())
            .status(transaction.getStatus())
            .createdAt(transaction.getCreatedAt())
            .updatedAt(transaction.getUpdatedAt())
            .build();
    }
}
