package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.CategoryDto;
import com.crudapplication.pecm.dto.DailyBreakDownDto;
import com.crudapplication.pecm.dto.ExpenseDto;

import java.util.List;

public interface ExpenseService {
    ExpenseDto createExpense(ExpenseDto expenseDto);

    ExpenseDto getExpenseById(Long expenseId);

    List<ExpenseDto> getAllExpenses();

    ExpenseDto updateExpense(Long expenseId , ExpenseDto updateExpense);

    void deleteExpense (Long expenseId);


    //  GET EXPENSES BY CATEGORY ID
    List<ExpenseDto> getExpensesByCategoryId(Long categoryId);
}
