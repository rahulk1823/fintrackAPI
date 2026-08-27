package com.fintrack.fintrackAPI.transactions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO for creating a new transaction
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionCreateDTO {
    
    @NotBlank(message = "Description cannot be blank")
    private String description;
    
    @NotNull(message = "Amount cannot be null")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    @NotBlank(message = "Type cannot be blank")
    private String type;
}
