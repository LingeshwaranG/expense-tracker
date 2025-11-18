package com.expensetracker.service;

import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    // Save or update an expense
    public Expense saveExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    // Get all expenses (ADMIN)
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    // Get one expense by ID
    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id).orElse(null);
    }

    // Delete expense by ID
    public void deleteExpenseById(Long id) {
        expenseRepository.deleteById(id);
    }

    // Get user's expenses (convenience)
    public List<Expense> getExpensesByUserId(Long userId) {
        return expenseRepository.findByUserId(userId);
    }

    // User + date + category filter (for normal users)
    public List<Expense> getExpensesByUserAndFilter(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            String category
    ) {
        return expenseRepository.findByUserAndDateCategory(userId, startDate, endDate, category);
    }

    // ADMIN: date + category filter for ALL users
    public List<Expense> getExpensesByFilter(
            LocalDate startDate,
            LocalDate endDate,
            String category
    ) {
        return expenseRepository.findByDateRangeAndCategory(startDate, endDate, category);
    }
}
