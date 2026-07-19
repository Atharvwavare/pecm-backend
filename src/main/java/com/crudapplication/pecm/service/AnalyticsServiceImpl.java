package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.*;
import com.crudapplication.pecm.entity.Budget;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.BudgetRepository;
import com.crudapplication.pecm.repository.ExpenseRepository;
import com.crudapplication.pecm.repository.IncomeRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final IncomeRepository incomeRepository;

    // Get currently logged-in user
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // -------------------- BUDGET ANALYTICS --------------------
    @Override
    public BudgetAnalyticsDto getBudgetAnalytics(int month, int year) {
        User user = getCurrentUser();

        Double budget = budgetRepository.findByUserAndMonthAndYear(user, month, year)
                .map(Budget::getAmount)
                .orElse(null); // fallback if budget not set

        double currentSpend = expenseRepository.getTotalExpenseByUser(user, month, year);

        // Calculate projected spending
        int today = LocalDate.now().getDayOfMonth();
        int totalDays = LocalDate.now().lengthOfMonth();
        double projected = today > 0 ? (currentSpend / today) * totalDays : currentSpend;

        double budgetAmount = budget != null ? budget : 0;

        String risk;
        if (budget == null || budgetAmount == 0) {
            risk = "N/A";
        } else if (projected < budgetAmount * 0.8) {
            risk = "SAFE";
        } else if (projected <= budgetAmount) {
            risk = "WARNING";
        } else {
            risk = "HIGH_RISK";
        }

        return new BudgetAnalyticsDto(
                budget,          // totalBudget
                currentSpend,    // totalSpent
                projected,       // projectedSpend
                risk
        );
    }

    // -------------------- BURN & SAVINGS --------------------
    @Override
    public BurnSavingsDto getBurnAndSavings(int month, int year) {
        User user = getCurrentUser();

        double totalExpense = expenseRepository.getTotalExpenseByUser(user, month, year);

        int daysPassed = LocalDate.now().getDayOfMonth();
        double burnRate = daysPassed > 0 ? totalExpense / daysPassed : totalExpense;

        Double income = incomeRepository.getMonthlyIncome(user, month, year);
        if (income == null) income = 0.0;

        double savingsRate = ((income - totalExpense) / income) * 100;

        return new BurnSavingsDto(
                burnRate,
                savingsRate,
                income,
                totalExpense,
                income - totalExpense // savings amount
        );
    }

    // -------------------- CATEGORY COMPARISON --------------------
// -------------------- CATEGORY COMPARISON --------------------
    @Override
    public List<CategoryComparisonDto> getCategoryComparison(int month, int year) {
        User user = getCurrentUser();

        int prevMonth = month == 1 ? 12 : month - 1;
        int prevYear = month == 1 ? year - 1 : year;

        List<CategoryReportDto> current = expenseRepository.getCategoryReportByUser(user, month, year);
        List<CategoryReportDto> previous = expenseRepository.getCategoryReportByUser(user, prevMonth, prevYear);

        Map<String, Double> previousMap = previous.stream()
                .collect(Collectors.toMap(
                        CategoryReportDto::getCategoryName,
                        CategoryReportDto::getTotalAmount
                ));

        List<CategoryComparisonDto> comparison = new ArrayList<>();
        for (CategoryReportDto curr : current) {
            double prevAmount = previousMap.getOrDefault(curr.getCategoryName(), 0.0);

            double percentChange;
            if (prevAmount == 0) {
                // No prior spending to compare against — treat as "new", not a real spike
                percentChange = curr.getTotalAmount() > 0 ? -1 : 0;
            } else {
                percentChange = ((curr.getTotalAmount() - prevAmount) / prevAmount) * 100;
            }

            comparison.add(new CategoryComparisonDto(
                    curr.getCategoryName(),
                    curr.getTotalAmount(),
                    prevAmount,
                    percentChange
            ));
        }

        return comparison;
    }

    // -------------------- ANOMALY DETECTION --------------------
    @Override
    public List<AnomalyDto> detectAnomalies(int month, int year) {
        List<CategoryComparisonDto> comparisons = getCategoryComparison(month, year);

        final double MIN_CURRENT_AMOUNT = 500; // ignore anomalies below this — tune as needed

        return comparisons.stream()
                .filter(c -> c.getPercentageChange() > 40)
                .filter(c -> c.getCurrentMonth() >= MIN_CURRENT_AMOUNT) // 🔥 new guard
                .map(c -> new AnomalyDto(
                        c.getCategory(),
                        c.getCurrentMonth(),
                        c.getPercentageChange(),
                        "⚠ Spending increased significantly in " + c.getCategory()
                                + " (" + String.format("%.0f", c.getPercentageChange()) + "% increase)"
                ))
                .collect(Collectors.toList());
    }
}