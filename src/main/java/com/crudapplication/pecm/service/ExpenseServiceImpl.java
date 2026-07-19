package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.DailyBreakDownDto;
import com.crudapplication.pecm.dto.DailyExpenseItemDto;
import com.crudapplication.pecm.dto.ExpenseDto;
import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.exception.ResourceNotFoundException;
import com.crudapplication.pecm.mapper.ExpenseMapper;
import com.crudapplication.pecm.repository.CategoryRepository;
import com.crudapplication.pecm.repository.ExpenseRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private  UserRepository userRepository;


    @Override
    public ExpenseDto createExpense(ExpenseDto expenseDto) {

        User user = getLoggedInUser();

        // 1️⃣ Fetch Category from DB
        Category category = categoryRepository.findById(expenseDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // SECURITY: category must belong to logged-in user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized category access");
        }

        // 2️⃣ Convert DTO → Entity
        Expense expense = ExpenseMapper.mapToExpense(expenseDto, category ,user);
        expense.setUser(user);
        // 3️⃣ Save Expense
        Expense savedExpense = expenseRepository.save(expense);
        // 4️⃣ Convert Entity → DTO
        return ExpenseMapper.mapToExpenseDto(savedExpense);


    }

    @Override
    public ExpenseDto getExpenseById(Long expenseId) {
        User user = getLoggedInUser();
        Expense  expense = expenseRepository.findById(expenseId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Expense  is Not exists Expense With given Id"+expenseId));
        if(!expense.getUser().getId().equals(user.getId())){
            throw new RuntimeException("UnAuthorized Access");
        }
        return ExpenseMapper.mapToExpenseDto(expense);
    }

    @Override
    public List<ExpenseDto> getAllExpenses() {
        User user = getLoggedInUser();
        List<Expense> expenses = expenseRepository.findByUser(user);
        return expenses.stream().map(ExpenseMapper::mapToExpenseDto)
                .collect(Collectors.toList());
    }

    @Override
    public ExpenseDto updateExpense(Long expenseId, ExpenseDto updateExpense) {
        Expense expense =  expenseRepository.findById(expenseId).orElseThrow(
                ()->new ResourceNotFoundException("Expense is not exists with given ID"+ expenseId));
        expense.setTitle(updateExpense.getTitle());
        expense.setAmount(updateExpense.getAmount());
        expense.setExpenseDate(updateExpense.getExpenseDate());
        Expense updateExpenseObj = expenseRepository.save(expense);
        return ExpenseMapper.mapToExpenseDto(updateExpenseObj);
    }

    @Override
    public void deleteExpense(Long expenseId) {
            Expense expense =  expenseRepository.findById(expenseId).orElseThrow(
                    ()->new ResourceNotFoundException("Expense is not exists with given ID"+expenseId));
            expenseRepository.deleteById(expenseId);

    }


    // GET EXPENSES BY CATEGORY ID
    @Override
    public List<ExpenseDto> getExpensesByCategoryId(Long categoryId) {
        User user = getLoggedInUser();
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        List<Expense> expenses = expenseRepository.findByCategoryIdAndUser(categoryId,user);

        return  expenses.stream()
                .map(ExpenseMapper::mapToExpenseDto)
                .collect(Collectors.toList());
    }
    private User getLoggedInUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        System.out.println("Logged in email from token: " + email);

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

}
