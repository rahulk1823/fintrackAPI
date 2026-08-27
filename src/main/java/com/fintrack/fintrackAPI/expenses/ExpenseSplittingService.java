package com.fintrack.fintrackAPI.expenses;

import com.fintrack.fintrackAPI.expenses.dto.*;
import com.fintrack.fintrackAPI.expenses.exception.InvalidExpenseSplitException;
import com.fintrack.fintrackAPI.expenses.exception.SharedExpenseNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing shared expenses and calculating balances
 * 
 * Handles expense creation with equal or custom splits, and computes net balances
 * between users for settlement purposes.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseSplittingService {
    
    private final SharedExpenseRepository sharedExpenseRepository;
    private final SharedExpenseParticipantRepository participantRepository;
    
    /**
     * Create a new shared expense with participants
     * 
     * @param userId The ID of the user creating the expense
     * @param dto The expense creation request
     * @return The created shared expense
     * @throws InvalidExpenseSplitException if splits are invalid
     */
    @Transactional
    public SharedExpenseResponseDTO createSharedExpense(Long userId, CreateSharedExpenseDTO dto) {
        log.info("Creating shared expense for creatorId={}, description={}, amount={}, splitType={}", 
            userId, dto.getDescription(), dto.getTotalAmount(), dto.getSplitType());
        
        // Validation: at least 2 participants required
        if (dto.getParticipants() == null || dto.getParticipants().size() < 2) {
            log.warn("Expense split validation failed: fewer than 2 participants");
            throw new InvalidExpenseSplitException("Shared expense must have at least 2 participants");
        }
        
        // Validation: single participant not allowed
        if (dto.getParticipants().size() == 1) {
            log.warn("Expense split validation failed: only 1 participant (edge case)");
            throw new InvalidExpenseSplitException("Cannot create expense with only 1 participant");
        }
        
        // Validation: split type must be EQUAL or CUSTOM
        if (!dto.getSplitType().equalsIgnoreCase("EQUAL") && !dto.getSplitType().equalsIgnoreCase("CUSTOM")) {
            log.warn("Expense split validation failed: invalid split type: {}", dto.getSplitType());
            throw new InvalidExpenseSplitException("Split type must be EQUAL or CUSTOM");
        }
        
        // Validation: for CUSTOM splits, verify shares sum to total
        if (dto.getSplitType().equalsIgnoreCase("CUSTOM")) {
            BigDecimal sum = dto.getParticipants().stream()
                .map(ParticipantShareDTO::getShareAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            if (sum.compareTo(dto.getTotalAmount()) != 0) {
                log.warn("Expense split validation failed: custom split amounts don't sum to total. Sum={}, Total={}", 
                    sum, dto.getTotalAmount());
                throw new InvalidExpenseSplitException(
                    String.format("Custom split amounts must sum to total amount. Sum: %s, Total: %s", sum, dto.getTotalAmount())
                );
            }
        }
        
        // Create shared expense
        SharedExpense expense = SharedExpense.builder()
            .creatorId(userId)
            .description(dto.getDescription())
            .totalAmount(dto.getTotalAmount())
            .splitType(dto.getSplitType())
            .status("ACTIVE")
            .build();
        
        SharedExpense saved = sharedExpenseRepository.save(expense);
        
        // Add participants with calculated shares
        if (dto.getSplitType().equalsIgnoreCase("EQUAL")) {
            BigDecimal sharePerPerson = dto.getTotalAmount()
                .divide(BigDecimal.valueOf(dto.getParticipants().size()), 4, RoundingMode.HALF_UP);
            
            for (ParticipantShareDTO participantDto : dto.getParticipants()) {
                SharedExpenseParticipant participant = SharedExpenseParticipant.builder()
                    .sharedExpense(saved)
                    .userId(participantDto.getUserId())
                    .shareAmount(sharePerPerson)
                    .build();
                participantRepository.save(participant);
            }
            
            log.info("Created shared expense with EQUAL split: id={}, participants={}, sharePerPerson={}", 
                saved.getId(), dto.getParticipants().size(), sharePerPerson);
        } else {
            // CUSTOM splits
            for (ParticipantShareDTO participantDto : dto.getParticipants()) {
                SharedExpenseParticipant participant = SharedExpenseParticipant.builder()
                    .sharedExpense(saved)
                    .userId(participantDto.getUserId())
                    .shareAmount(participantDto.getShareAmount())
                    .build();
                participantRepository.save(participant);
            }
            
            log.info("Created shared expense with CUSTOM split: id={}, participants={}", 
                saved.getId(), dto.getParticipants().size());
        }
        
        // Reload to get participants
        saved = sharedExpenseRepository.findById(saved.getId()).orElse(saved);
        return mapToDTO(saved);
    }
    
    /**
     * Get all pending balances for a user
     * 
     * Computes net balance with each other user involved in shared expenses.
     * Positive amount = they owe the user, Negative = user owes them
     * 
     * @param userId The ID of the user
     * @return List of BalanceDTOs showing who owes whom
     */
    @Transactional(readOnly = true)
    public List<BalanceDTO> getPendingBalances(Long userId) {
        log.info("Computing pending balances for userId={}", userId);
        
        // Get all expenses involving this user (as creator or participant)
        List<SharedExpense> expenses = sharedExpenseRepository.findByUserInvolvement(userId, Pageable.unpaged())
            .getContent();
        
        // Map: other user ID -> total balance (positive = they owe user, negative = user owes them)
        Map<Long, BigDecimal> netBalances = new HashMap<>();
        
        for (SharedExpense expense : expenses) {
            // Find this user's share (could be 0 if user is creator only)
            BigDecimal userShare = expense.getParticipants().stream()
                .filter(p -> p.getUserId().equals(userId))
                .map(SharedExpenseParticipant::getShareAmount)
                .findFirst()
                .orElse(BigDecimal.ZERO);
            
            // Distribute the expense to other participants
            for (SharedExpenseParticipant participant : expense.getParticipants()) {
                if (!participant.getUserId().equals(userId)) {
                    Long otherUserId = participant.getUserId();
                    BigDecimal participantShare = participant.getShareAmount();
                    
                    // If user's share > 0, they paid this person's portion: they're owed
                    // If participant's share > user's share, participant owes user
                    BigDecimal balance = userShare.subtract(participantShare);
                    
                    netBalances.merge(otherUserId, balance, BigDecimal::add);
                }
            }
        }
        
        // Convert to BalanceDTOs, filtering out zero balances
        List<BalanceDTO> balances = netBalances.entrySet().stream()
            .filter(e -> e.getValue().compareTo(BigDecimal.ZERO) != 0)
            .map(e -> BalanceDTO.builder()
                .userId(e.getKey())
                .amount(e.getValue().abs())
                .type(e.getValue().compareTo(BigDecimal.ZERO) > 0 ? "OWES_YOU" : "YOU_OWE")
                .build())
            .collect(Collectors.toList());
        
        log.info("Computed {} pending balances for userId={}", balances.size(), userId);
        return balances;
    }
    
    /**
     * Get a shared expense by ID
     * 
     * @param id The expense ID
     * @param userId The requesting user ID (for authorization)
     * @return The shared expense
     * @throws SharedExpenseNotFoundException if not found or user has no access
     */
    @Transactional(readOnly = true)
    public SharedExpenseResponseDTO getExpenseById(Long id, Long userId) {
        log.info("Fetching expense id={} for userId={}", id, userId);
        
        SharedExpense expense = sharedExpenseRepository.findByIdAndUserInvolvement(id, userId)
            .orElseThrow(() -> {
                log.warn("Expense not found or access denied: id={}, userId={}", id, userId);
                return new SharedExpenseNotFoundException("Shared expense not found or access denied");
            });
        
        return mapToDTO(expense);
    }
    
    /**
     * Get all shared expenses for a user
     * 
     * @param userId The ID of the user
     * @param pageable Pagination parameters
     * @return Page of shared expenses
     */
    @Transactional(readOnly = true)
    public Page<SharedExpenseResponseDTO> getUserExpenses(Long userId, Pageable pageable) {
        log.info("Fetching expenses for userId={}, page={}", userId, pageable.getPageNumber());
        
        return sharedExpenseRepository.findByUserInvolvement(userId, pageable)
            .map(this::mapToDTO);
    }
    
    /**
     * Map SharedExpense entity to DTO
     */
    private SharedExpenseResponseDTO mapToDTO(SharedExpense expense) {
        List<ParticipantShareDTO> participantDtos = expense.getParticipants().stream()
            .map(p -> ParticipantShareDTO.builder()
                .userId(p.getUserId())
                .shareAmount(p.getShareAmount())
                .build())
            .collect(Collectors.toList());
        
        return SharedExpenseResponseDTO.builder()
            .id(expense.getId())
            .creatorId(expense.getCreatorId())
            .description(expense.getDescription())
            .totalAmount(expense.getTotalAmount())
            .splitType(expense.getSplitType())
            .status(expense.getStatus())
            .participants(participantDtos)
            .createdAt(expense.getCreatedAt())
            .updatedAt(expense.getUpdatedAt())
            .build();
    }
}
