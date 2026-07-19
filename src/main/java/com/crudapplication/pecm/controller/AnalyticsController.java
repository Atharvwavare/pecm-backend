package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.*;
import com.crudapplication.pecm.entity.Budget;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.BudgetRepository;
import com.crudapplication.pecm.repository.UserRepository;
import com.crudapplication.pecm.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }


    @GetMapping("/budget")
    public BudgetAnalyticsDto budget(
            @RequestParam int month,
            @RequestParam int year) {

        return analyticsService.getBudgetAnalytics(month, year);
    }

    @GetMapping("/burn-savings")
    public BurnSavingsDto burnSavings(
            @RequestParam int month,
            @RequestParam int year) {

        return analyticsService.getBurnAndSavings(month, year);
    }

    @GetMapping("/category-comparison")
    public List<CategoryComparisonDto> categoryComparison(
            @RequestParam int month,
            @RequestParam int year) {

        return analyticsService.getCategoryComparison(month, year);
    }

    @GetMapping("/anomalies")
    public List<AnomalyDto> anomalies(
            @RequestParam int month,
            @RequestParam int year) {

        return analyticsService.detectAnomalies(month, year);
    }

    @PostMapping("/budgets/set")
    public Budget setBudget(@RequestBody BudgetDto budgetDto) {
        User user = getCurrentUser();

        // Check if budget exists for this month/year
        Budget budget = budgetRepository
                .findByUserAndMonthAndYear(user, budgetDto.getMonth(), budgetDto.getYear())
                .orElse(new Budget());

        budget.setUser(user);
        budget.setMonth(budgetDto.getMonth());
        budget.setYear(budgetDto.getYear());
        budget.setAmount(budgetDto.getAmount());

        return budgetRepository.save(budget);
    }
}
