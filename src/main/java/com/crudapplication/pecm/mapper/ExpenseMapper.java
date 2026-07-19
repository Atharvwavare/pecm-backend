package com.crudapplication.pecm.mapper;

import com.crudapplication.pecm.dto.ExpenseDto;
import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.entity.User;

public class ExpenseMapper {

    public static ExpenseDto mapToExpenseDto(Expense expense) {
        return new ExpenseDto(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getCategory().getId(),
                expense.getCategory().getName()
        );
    }

    public static Expense mapToExpense(ExpenseDto expenseDto, Category category, User user) {
        return new Expense(
                user,
                expenseDto.getId(),
                expenseDto.getTitle(),
                expenseDto.getAmount(),
                expenseDto.getExpenseDate(),
                category
        );
    }
}
