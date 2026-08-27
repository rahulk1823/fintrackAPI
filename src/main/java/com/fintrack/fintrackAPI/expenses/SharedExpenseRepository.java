package com.fintrack.fintrackAPI.expenses;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for SharedExpense entity
 */
@Repository
public interface SharedExpenseRepository extends JpaRepository<SharedExpense, Long> {
    
    /**
     * Find all non-deleted shared expenses created by a user
     */
    @Query("SELECT se FROM SharedExpense se WHERE se.creatorId = :creatorId AND se.deletedAt IS NULL ORDER BY se.createdAt DESC")
    Page<SharedExpense> findByCreatorIdAndNotDeleted(@Param("creatorId") Long creatorId, Pageable pageable);
    
    /**
     * Find all shared expenses involving a user (as participant or creator)
     */
    @Query("SELECT DISTINCT se FROM SharedExpense se " +
           "LEFT JOIN se.participants p " +
           "WHERE (se.creatorId = :userId OR p.userId = :userId) AND se.deletedAt IS NULL " +
           "ORDER BY se.createdAt DESC")
    Page<SharedExpense> findByUserInvolvement(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find a shared expense by ID for a specific user (creator or participant)
     */
    @Query("SELECT se FROM SharedExpense se " +
           "LEFT JOIN se.participants p " +
           "WHERE se.id = :id AND (se.creatorId = :userId OR p.userId = :userId) AND se.deletedAt IS NULL")
    Optional<SharedExpense> findByIdAndUserInvolvement(@Param("id") Long id, @Param("userId") Long userId);
}
