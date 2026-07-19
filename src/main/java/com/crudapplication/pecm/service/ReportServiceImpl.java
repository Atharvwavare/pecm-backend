package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.*;
import com.crudapplication.pecm.entity.Budget;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.BudgetRepository;
import com.crudapplication.pecm.repository.ExpenseRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository; // ✅ added, same as FeaturedReportServiceImpl

    // 🔐 Get logged-in user
    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public MonthlySummaryDto getMonthlySummary(int month, int year) {

        User user = getCurrentUser();

        double totalExpense =
                expenseRepository.getTotalExpenseByUser(user, month, year);

        Long totalCategories =
                expenseRepository.getTotalCategoriesByUser(user, month, year);

        // Highest Spending Day (Safe JPQL version)
        List<Double> dailyTotals =
                expenseRepository.getDailyTotalsByUser(user, month, year);

        double highestSpendingDay =
                dailyTotals.isEmpty() ? 0.0 : dailyTotals.get(0);

        List<String> categories =
                expenseRepository.getMostUsedCategoryByUser(user, month, year);

        String mostUsedCategory =
                categories.isEmpty() ? "N/A" : categories.get(0);

        return new MonthlySummaryDto(
                totalExpense,
                totalCategories != null ? totalCategories : 0L,
                highestSpendingDay,
                mostUsedCategory
        );
    }

    @Override
    public List<CategoryReportDto> getCategoryReport(int month, int year) {

        User user = getCurrentUser();

        return expenseRepository.getCategoryReportByUser(user, month, year);
    }

    @Override
    public List<MonthlyTrendDto> getLastSixMonthsTrend() {

        User user = getCurrentUser();

        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

        return expenseRepository.getMonthlyTrendByUser(user, sixMonthsAgo);
    }

    @Override
    public List<DailyBreakDownDto> getDailyBreakDown(int month, int year) {

        User user = getCurrentUser();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Expense> expenses =
                expenseRepository.findByUserIdAndExpenseDateBetween(
                        user.getId(), start, end);

        Map<LocalDate, List<Expense>> grouped =
                expenses.stream().collect(Collectors.groupingBy(Expense::getExpenseDate));

        // ✅ Fetch the user's monthly budget (same lookup FeaturedReportServiceImpl uses)
        // and spread it evenly across the days in the month to get a real daily limit.
        Budget budget = budgetRepository
                .findByUserAndMonthAndYear(user, month, year)
                .orElse(null);

        double monthlyBudget = (budget != null && budget.getAmount() != null)
                ? budget.getAmount()
                : 0.0;

        int daysInMonth = start.lengthOfMonth();
        double dailyBudget = monthlyBudget > 0 ? monthlyBudget / daysInMonth : 0.0;

        return grouped.entrySet().stream().map(entry -> {

                    LocalDate date = entry.getKey();
                    List<Expense> dailyExpenses = entry.getValue();

                    double total = dailyExpenses.stream()
                            .mapToDouble(Expense::getAmount)
                            .sum();

                    List<DailyExpenseItemDto> items = dailyExpenses.stream()
                            .map(exp -> new DailyExpenseItemDto(
                                    exp.getTitle(),
                                    exp.getCategory().getName(),
                                    exp.getAmount(),
                                    // guard against divide-by-zero if a day's total is 0
                                    total > 0 ? (exp.getAmount() / total) * 100 : 0.0
                            ))
                            .collect(Collectors.toList());

                    return new DailyBreakDownDto(date, total, dailyBudget, items);

                }).sorted(Comparator.comparing((DailyBreakDownDto d) -> d.getDate()).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getMonthlySpending() {

        User user = getCurrentUser(); // ✅ now internal

        List<Object[]> results =
                expenseRepository.getMonthlySpendingByUser(user.getId());

        List<Map<String, Object>> response = new ArrayList<>();

        for (Object[] row : results) {

            Map<String, Object> map = new HashMap<>();
            map.put("name", row[0]);
            map.put("amount", row[1]);

            response.add(map);
        }

        return response;
    }
}