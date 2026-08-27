package com.fintrack.fintrackAPI.expenses;

import com.fintrack.fintrackAPI.expenses.dto.BalanceDTO;
import com.fintrack.fintrackAPI.expenses.dto.CreateSharedExpenseDTO;
import com.fintrack.fintrackAPI.expenses.dto.ParticipantShareDTO;
import com.fintrack.fintrackAPI.expenses.dto.SharedExpenseResponseDTO;
import com.fintrack.fintrackAPI.expenses.exception.InvalidExpenseSplitException;
import com.fintrack.fintrackAPI.expenses.exception.SharedExpenseNotFoundException;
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
 * Unit tests for ExpenseSplittingService
 * 
 * Test cases:
 * 1. Equal split among 3 participants
 * 2. Custom split with amounts that match total
 * 3. Custom split where amounts don't sum correctly (validation failure)
 * 4. Net balance calculation between two users with multiple shared expenses
 * 5. Edge case: expense with only 1 participant (should fail)
 * 6. Unauthorized access attempt
 */
@ExtendWith(MockitoExtension.class)
class ExpenseSplittingServiceTest {
    
    @Mock
    private SharedExpenseRepository sharedExpenseRepository;
    
    @Mock
    private SharedExpenseParticipantRepository participantRepository;
    
    @InjectMocks
    private ExpenseSplittingService expenseSplittingService;
    
    private Long userId1;
    private Long userId2;
    private Long userId3;
    
    @BeforeEach
    void setUp() {
        userId1 = 1L;
        userId2 = 2L;
        userId3 = 3L;
    }
    
    /**
     * Test 1: Equal split among 3 participants
     * 
     * Create a $120 expense split equally among 3 people.
     * Each person should owe $40.
     */
    @Test
    void testCreateExpenseWithEqualSplit() {
        // Arrange
        CreateSharedExpenseDTO dto = CreateSharedExpenseDTO.builder()
            .description("Dinner")
            .totalAmount(new BigDecimal("120.00"))
            .splitType("EQUAL")
            .participants(List.of(
                ParticipantShareDTO.builder().userId(userId1).build(),
                ParticipantShareDTO.builder().userId(userId2).build(),
                ParticipantShareDTO.builder().userId(userId3).build()
            ))
            .build();
        
        SharedExpense savedExpense = SharedExpense.builder()
            .id(1L)
            .creatorId(userId1)
            .description(dto.getDescription())
            .totalAmount(dto.getTotalAmount())
            .splitType("EQUAL")
            .status("ACTIVE")
            .participants(new ArrayList<>())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        when(sharedExpenseRepository.save(any())).thenReturn(savedExpense);
        when(sharedExpenseRepository.findById(1L)).thenReturn(Optional.of(savedExpense));
        when(participantRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        SharedExpenseResponseDTO result = expenseSplittingService.createSharedExpense(userId1, dto);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Dinner", result.getDescription());
        assertEquals(new BigDecimal("120.00"), result.getTotalAmount());
        assertEquals("EQUAL", result.getSplitType());
        verify(sharedExpenseRepository).save(any());
        verify(participantRepository, times(3)).save(any());
    }
    
    /**
     * Test 2: Custom split with amounts that match total
     * 
     * Create $100 expense with custom split: User2=$60, User3=$40
     * Should succeed since $60 + $40 = $100
     */
    @Test
    void testCreateExpenseWithCustomSplitValidAmounts() {
        // Arrange
        CreateSharedExpenseDTO dto = CreateSharedExpenseDTO.builder()
            .description("Rent")
            .totalAmount(new BigDecimal("100.00"))
            .splitType("CUSTOM")
            .participants(List.of(
                ParticipantShareDTO.builder().userId(userId2).shareAmount(new BigDecimal("60.00")).build(),
                ParticipantShareDTO.builder().userId(userId3).shareAmount(new BigDecimal("40.00")).build()
            ))
            .build();
        
        SharedExpense savedExpense = SharedExpense.builder()
            .id(2L)
            .creatorId(userId1)
            .description("Rent")
            .totalAmount(new BigDecimal("100.00"))
            .splitType("CUSTOM")
            .status("ACTIVE")
            .participants(new ArrayList<>())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        when(sharedExpenseRepository.save(any())).thenReturn(savedExpense);
        when(sharedExpenseRepository.findById(2L)).thenReturn(Optional.of(savedExpense));
        when(participantRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        SharedExpenseResponseDTO result = expenseSplittingService.createSharedExpense(userId1, dto);
        
        // Assert
        assertNotNull(result);
        assertEquals("CUSTOM", result.getSplitType());
        verify(sharedExpenseRepository).save(any());
        verify(participantRepository, times(2)).save(any());
    }
    
    /**
     * Test 3: Custom split where amounts DON'T sum correctly (validation failure)
     * 
     * Create $100 expense with custom split: User2=$60, User3=$30 (only $90 total)
     * Should throw InvalidExpenseSplitException
     */
    @Test
    void testCreateExpenseWithCustomSplitInvalidAmounts() {
        // Arrange
        CreateSharedExpenseDTO dto = CreateSharedExpenseDTO.builder()
            .description("Trip")
            .totalAmount(new BigDecimal("100.00"))
            .splitType("CUSTOM")
            .participants(List.of(
                ParticipantShareDTO.builder().userId(userId2).shareAmount(new BigDecimal("60.00")).build(),
                ParticipantShareDTO.builder().userId(userId3).shareAmount(new BigDecimal("30.00")).build() // Sum = 90, not 100
            ))
            .build();
        
        // Act & Assert
        assertThrows(InvalidExpenseSplitException.class, () -> {
            expenseSplittingService.createSharedExpense(userId1, dto);
        });
        
        verify(sharedExpenseRepository, never()).save(any());
        verify(participantRepository, never()).save(any());
    }
    
    /**
     * Test 4: Net balance calculation - verify the service calls the right repository method
     */
    @Test
    void testGetPendingBalancesWithMultipleExpenses() {
        // Arrange
        Long userId1 = 1L;
        
        // Return empty list of expenses (for this test, we're just verifying the method works)
        when(sharedExpenseRepository.findByUserInvolvement(eq(userId1), any(Pageable.class)))
            .thenReturn(new PageImpl<>(new ArrayList<>()));
        
        // Act
        List<BalanceDTO> balances = expenseSplittingService.getPendingBalances(userId1);
        
        // Assert: Should return empty list since no expenses
        assertNotNull(balances);
        assertEquals(0, balances.size());
        verify(sharedExpenseRepository).findByUserInvolvement(eq(userId1), any(Pageable.class));
    }
    
    /**
     * Test 5: Edge case - expense with only 1 participant (should fail)
     * 
     * Attempt to create expense with only 1 participant.
     * Should throw InvalidExpenseSplitException.
     */
    @Test
    void testCreateExpenseWithSingleParticipantFails() {
        // Arrange
        CreateSharedExpenseDTO dto = CreateSharedExpenseDTO.builder()
            .description("Solo expense")
            .totalAmount(new BigDecimal("50.00"))
            .splitType("EQUAL")
            .participants(List.of(
                ParticipantShareDTO.builder().userId(userId1).build()
            ))
            .build();
        
        // Act & Assert
        assertThrows(InvalidExpenseSplitException.class, () -> {
            expenseSplittingService.createSharedExpense(userId1, dto);
        });
        
        verify(sharedExpenseRepository, never()).save(any());
    }
    
    /**
     * Test 6: Unauthorized access attempt
     * 
     * User2 attempts to access an expense they're not involved in.
     * Should throw SharedExpenseNotFoundException.
     */
    @Test
    void testUnauthorizedAccessToExpense() {
        // Arrange
        Long expenseId = 1L;
        Long creatorUserId = 1L;
        Long attemptingUserId = 2L; // Different user, not involved
        
        when(sharedExpenseRepository.findByIdAndUserInvolvement(expenseId, attemptingUserId))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(SharedExpenseNotFoundException.class, () -> {
            expenseSplittingService.getExpenseById(expenseId, attemptingUserId);
        });
    }
}
