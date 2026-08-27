package com.fintrack.fintrackAPI.expenses.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for creating a shared expense
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSharedExpenseDTO {
    
    private String description;
    private BigDecimal totalAmount;
    private String splitType; // "EQUAL" or "CUSTOM"
    private List<ParticipantShareDTO> participants;
}
