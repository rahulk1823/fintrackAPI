package com.fintrack.fintrackAPI.expenses.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO for user balance (who owes whom)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceDTO {
    
    private Long userId; // The other user
    private String userName; // Optional: user name for display
    private BigDecimal amount; // Positive = they owe you, Negative = you owe them
    private String type; // "OWES_YOU" or "YOU_OWE"
}
