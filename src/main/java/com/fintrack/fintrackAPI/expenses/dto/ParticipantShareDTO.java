package com.fintrack.fintrackAPI.expenses.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO for participant share in a shared expense
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParticipantShareDTO {
    
    private Long userId;
    private BigDecimal shareAmount; // For CUSTOM splits; null or ignored for EQUAL splits
}
