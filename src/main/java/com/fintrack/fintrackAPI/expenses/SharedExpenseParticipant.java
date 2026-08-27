package com.fintrack.fintrackAPI.expenses;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * SharedExpenseParticipant entity representing a participant in a shared expense
 * 
 * Each participant has a share amount (their portion of the expense)
 */
@Entity
@Table(name = "shared_expense_participants", indexes = {
    @Index(name = "idx_shared_expense_id", columnList = "shared_expense_id"),
    @Index(name = "idx_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SharedExpenseParticipant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_expense_id", nullable = false)
    private SharedExpense sharedExpense;
    
    @NotNull(message = "User ID cannot be null")
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @NotNull(message = "Share amount cannot be null")
    @Positive(message = "Share amount must be positive")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal shareAmount;
}
