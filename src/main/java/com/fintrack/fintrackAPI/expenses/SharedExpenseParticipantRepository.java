package com.fintrack.fintrackAPI.expenses;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for SharedExpenseParticipant entity
 */
@Repository
public interface SharedExpenseParticipantRepository extends JpaRepository<SharedExpenseParticipant, Long> {
    
    /**
     * Find all participants for a shared expense
     */
    List<SharedExpenseParticipant> findBySharedExpenseId(Long sharedExpenseId);
    
    /**
     * Find all shared expenses a user is a participant in
     */
    List<SharedExpenseParticipant> findByUserId(Long userId);
}
