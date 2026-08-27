package com.fintrack.fintrackAPI.expenses.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for shared expense response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SharedExpenseResponseDTO {
    
    private Long id;
    private Long creatorId;
    private String description;
    private BigDecimal totalAmount;
    private String splitType;
    private String status;
    private List<ParticipantShareDTO> participants;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
