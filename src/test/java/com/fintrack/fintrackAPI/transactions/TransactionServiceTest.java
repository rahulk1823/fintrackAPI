package com.fintrack.fintrackAPI.transactions;

import com.fintrack.fintrackAPI.transactions.dto.TransactionCreateDTO;
import com.fintrack.fintrackAPI.transactions.dto.TransactionResponseDTO;
import com.fintrack.fintrackAPI.transactions.exception.InvalidTransactionException;
import com.fintrack.fintrackAPI.transactions.exception.TransactionNotFoundException;
import com.fintrack.fintrackAPI.transactions.exception.UnauthorizedAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransactionService
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @InjectMocks
    private TransactionService transactionService;
    
    private Long userId;
    private TransactionCreateDTO transactionCreateDTO;
    
    @BeforeEach
    void setUp() {
        userId = 1L;
        transactionCreateDTO = TransactionCreateDTO.builder()
            .description("Test transaction")
            .amount(new BigDecimal("100.00"))
            .type("EXPENSE")
            .build();
    }
    
    /**
     * Test: Create a transaction successfully
     */
    @Test
    void testCreateTransactionSuccess() {
        // Arrange
        Transaction transaction = Transaction.builder()
            .id(1L)
            .userId(userId)
            .description(transactionCreateDTO.getDescription())
            .amount(transactionCreateDTO.getAmount())
            .type(transactionCreateDTO.getType())
            .status("COMPLETED")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        when(transactionRepository.save(any())).thenReturn(transaction);
        
        // Act
        TransactionResponseDTO result = transactionService.create(userId, transactionCreateDTO);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(userId, result.getUserId());
        assertEquals("Test transaction", result.getDescription());
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        verify(transactionRepository).save(any());
    }
    
    /**
     * Test: Create transaction with invalid user ID (null)
     */
    @Test
    void testCreateTransactionWithInvalidUserId() {
        // Act & Assert
        assertThrows(InvalidTransactionException.class, () -> {
            transactionService.create(null, transactionCreateDTO);
        });
        verify(transactionRepository, never()).save(any());
    }
    
    /**
     * Test: Get transactions for a user (authorized)
     */
    @Test
    void testGetTransactionsByUserAuthorized() {
        // Arrange
        Transaction transaction = Transaction.builder()
            .id(1L)
            .userId(userId)
            .description("Test")
            .amount(new BigDecimal("50.00"))
            .type("INCOME")
            .status("COMPLETED")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        when(transactionRepository.findByUserIdAndNotDeleted(userId, Pageable.unpaged()))
            .thenReturn(new PageImpl<>(List.of(transaction)));
        
        // Act
        org.springframework.data.domain.Page<TransactionResponseDTO> result = 
            transactionService.getByUser(userId, userId, Pageable.unpaged());
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test", result.getContent().get(0).getDescription());
    }
    
    /**
     * Test: Get transactions for a user (unauthorized)
     */
    @Test
    void testGetTransactionsByUserUnauthorized() {
        Long otherUserId = 2L;
        
        // Act & Assert
        assertThrows(UnauthorizedAccessException.class, () -> {
            transactionService.getByUser(userId, otherUserId, Pageable.unpaged());
        });
    }
    
    /**
     * Test: Get a specific transaction (authorized)
     */
    @Test
    void testGetTransactionByIdAuthorized() {
        // Arrange
        Long transactionId = 1L;
        Transaction transaction = Transaction.builder()
            .id(transactionId)
            .userId(userId)
            .description("Specific transaction")
            .amount(new BigDecimal("75.00"))
            .type("EXPENSE")
            .status("COMPLETED")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.of(transaction));
        
        // Act
        TransactionResponseDTO result = transactionService.getById(transactionId, userId);
        
        // Assert
        assertNotNull(result);
        assertEquals("Specific transaction", result.getDescription());
        assertEquals(new BigDecimal("75.00"), result.getAmount());
    }
    
    /**
     * Test: Get a transaction that doesn't exist
     */
    @Test
    void testGetTransactionByIdNotFound() {
        // Arrange
        Long transactionId = 999L;
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(TransactionNotFoundException.class, () -> {
            transactionService.getById(transactionId, userId);
        });
    }
    
    /**
     * Test: Delete all transactions (authorized)
     */
    @Test
    void testDeleteAllTransactionsAuthorized() {
        // Arrange
        List<Transaction> transactions = List.of(
            Transaction.builder().id(1L).userId(userId).amount(new BigDecimal("10.00")).build(),
            Transaction.builder().id(2L).userId(userId).amount(new BigDecimal("20.00")).build()
        );
        
        when(transactionRepository.findAllByUserIdAndNotDeleted(userId))
            .thenReturn(transactions);
        doNothing().when(transactionRepository)
            .softDeleteByUserId(eq(userId), any(LocalDateTime.class), any(LocalDateTime.class));
        
        // Act
        transactionService.deleteAll(userId, userId);
        
        // Assert
        verify(transactionRepository).softDeleteByUserId(eq(userId), any(LocalDateTime.class), any(LocalDateTime.class));
    }
    
    /**
     * Test: Delete all transactions (unauthorized)
     */
    @Test
    void testDeleteAllTransactionsUnauthorized() {
        Long otherUserId = 2L;
        
        // Act & Assert
        assertThrows(UnauthorizedAccessException.class, () -> {
            transactionService.deleteAll(userId, otherUserId);
        });
        verify(transactionRepository, never()).softDeleteByUserId(any(), any(), any());
    }
}
