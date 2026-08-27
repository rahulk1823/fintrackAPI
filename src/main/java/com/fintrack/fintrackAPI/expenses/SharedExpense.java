package com.fintrack.fintrackAPI.expenses;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SharedExpense entity representing a shared expense split among participants
 * 
 * Supports both equal and custom splits. Maintains a list of participants and their shares.
 */
@Entity
@Table(name = "shared_expenses", indexes = {
    @Index(name = "idx_creator_id", columnList = "creator_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SharedExpense {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Creator ID cannot be null")
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;
    
    @NotBlank(message = "Description cannot be blank")
    @Column(nullable = false)
    private String description;
    
    @NotNull(message = "Total amount cannot be null")
    @Positive(message = "Total amount must be positive")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount;
    
    @NotBlank(message = "Split type cannot be blank")
    @Column(nullable = false)
    private String splitType; // "EQUAL" or "CUSTOM"
    
    @Column(nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
    
    @OneToMany(mappedBy = "sharedExpense", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SharedExpenseParticipant> participants = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    /**
     * Check if expense is deleted (soft delete)
     */
    public boolean isDeleted() {
        return deletedAt != null;
    }
    
    /**
     * Get total number of participants
     */
    public int getParticipantCount() {
        return participants != null ? participants.size() : 0;
    }
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) {
            status = "ACTIVE";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
