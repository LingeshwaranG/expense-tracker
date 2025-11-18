package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Get expenses for a specific user
    List<Expense> findByUserId(Long userId);

    // USER FILTER: user + date + category
    @Query("""
            SELECT e FROM Expense e
            WHERE e.user.id = :userId
            AND e.date BETWEEN :startDate AND :endDate
            AND (:category = 'All' OR e.category = :category)
            """)
    List<Expense> findByUserAndDateCategory(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("category") String category
    );

    // ADMIN FILTER: all users + date + category
    @Query("""
            SELECT e FROM Expense e
            WHERE e.date BETWEEN :startDate AND :endDate
            AND (:category = 'All' OR e.category = :category)
            """)
    List<Expense> findByDateRangeAndCategory(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("category") String category
    );
}
