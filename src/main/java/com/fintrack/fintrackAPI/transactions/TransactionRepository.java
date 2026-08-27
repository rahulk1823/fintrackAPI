package com.fintrack.fintrackAPI.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Transaction entity with support for pagination and soft deletes
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Find all non-deleted transactions for a specific user with pagination
     */
    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.deletedAt IS NULL ORDER BY t.createdAt DESC")
    Page<Transaction> findByUserIdAndNotDeleted(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find a transaction by ID and verify ownership
     */
    @Query("SELECT t FROM Transaction t WHERE t.id = :id AND t.userId = :userId AND t.deletedAt IS NULL")
    Optional<Transaction> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * Find all non-deleted transactions for a user (without pagination)
     */
    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.deletedAt IS NULL ORDER BY t.createdAt DESC")
    List<Transaction> findAllByUserIdAndNotDeleted(@Param("userId") Long userId);
    
    /**
     * Soft delete all transactions for a user (marks with deletedAt timestamp)
     */
    @Query("UPDATE Transaction t SET t.deletedAt = :deletedAt, t.updatedAt = :updatedAt WHERE t.userId = :userId AND t.deletedAt IS NULL")
    void softDeleteByUserId(@Param("userId") Long userId, @Param("deletedAt") LocalDateTime deletedAt, @Param("updatedAt") LocalDateTime updatedAt);
}
