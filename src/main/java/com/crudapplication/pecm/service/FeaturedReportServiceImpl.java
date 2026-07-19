package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.BudgetDto;
import com.crudapplication.pecm.dto.BudgetForecastDto;
import com.crudapplication.pecm.dto.FinancialHealthScoreDto;
import com.crudapplication.pecm.dto.HeatmapDto;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeaturedReportServiceImpl  implements FeaturedReportService{

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
//    added
    private final BudgetRepository budgetRepository;

    // 🔐 Same secure user method (like your ReportServiceImpl)
    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    @Override
    public List<String> generateSmartInsights(int month,int year) {

        User user = getCurrentUser();

        List<String> insights = new ArrayList<>();



        double currentMonthTotal =
                expenseRepository.getTotalExpenseByUser(user, month, year);

        LocalDate selectedDate = LocalDate.of(year, month, 1);

        double lastMonthTotal =
                expenseRepository.getTotalExpenseByUser(
                        user,
                        selectedDate.minusMonths(1).getMonthValue(),
                        selectedDate.minusMonths(1).getYear()
                );

        if (currentMonthTotal > lastMonthTotal) {
            insights.add("Your spending increased compared to last month.");
        } else if (currentMonthTotal < lastMonthTotal) {
            insights.add("Great! You reduced spending compared to last month.");
        } else {
            insights.add("Your spending is stable compared to last month.");
        }

        // 💰 Budget-based insight
//        dynamic budget:user can add its own budget there
        Budget budget = budgetRepository
                .findByUserAndMonthAndYear(user, month, year)
                .orElse(null);

        double monthlyBudget = (budget != null) ? budget.getAmount() : 0;

        if (monthlyBudget > 0 && currentMonthTotal > monthlyBudget) {
            insights.add("Warning: You have exceeded your monthly budget!");
        } else if (monthlyBudget > 0 && currentMonthTotal > (0.8 * monthlyBudget)) {
            insights.add("Alert: You have used more than 80% of your budget.");
        }
        return insights;
    }



//    Budget Forecast
@Override
public BudgetForecastDto getBudgetForecast(int month, int year) {

    User user = getCurrentUser();

    LocalDate date = LocalDate.of(year, month, 1);

    // ✅ Fetch budget dynamically from DB
    Budget budget = budgetRepository
            .findByUserAndMonthAndYear(user, month, year)
            .orElse(null);

    double monthlyBudget = (budget != null) ? budget.getAmount() : 0;

    double currentSpend =
            expenseRepository.getTotalExpenseByUser(user, month, year);

    // ✅ FIX: use 'date' instead of 'now'
    int daysPassed = LocalDate.now().getMonthValue() == month &&
            LocalDate.now().getYear() == year
            ? LocalDate.now().getDayOfMonth()
            : date.lengthOfMonth(); // if past month → assume full month completed

    int totalDays = date.lengthOfMonth();

    double projected =
            daysPassed == 0 ? 0 :
                    (currentSpend / daysPassed) * totalDays;

    return new BudgetForecastDto(
            monthlyBudget,
            currentSpend,
            projected
    );
}

//    financial Logic
    @Override
    public FinancialHealthScoreDto getFinancialHealthScore(int month, int year) {

        User user = getCurrentUser();

        Budget budget = budgetRepository
                .findByUserAndMonthAndYear(user, month, year)
                .orElse(null);

        double monthlyBudget = (budget != null) ? budget.getAmount() : 1;

        double currentSpend =
                expenseRepository.getTotalExpenseByUser(user, month, year);

        int score = (int) ((1 - (currentSpend / monthlyBudget)) * 100);

        if (score < 0) score = 0;
        if (score > 100) score = 100;

        String status;

        if (score > 75) status = "Excellent";
        else if (score > 50) status = "Good";
        else if (score > 30) status = "Moderate";
        else status = "Critical";

        return new FinancialHealthScoreDto(score, status);
    }


//    Heatmap
@Override
public List<HeatmapDto> getHeatmapData(int month, int year) {

    User user = getCurrentUser();

    LocalDate start = LocalDate.of(year, month, 1);
    LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

    List<Expense> expenses =
            expenseRepository.findByUserIdAndExpenseDateBetween(
                    user.getId(), start, end);

    // 🔥 FIX HERE
    Map<LocalDate, Double> dailyTotals =
            expenses.stream()
                    .collect(Collectors.groupingBy(
                            Expense::getExpenseDate,
                            Collectors.summingDouble(Expense::getAmount)
                    ));

    List<HeatmapDto> result = new ArrayList<>();

    for (int i = 1; i <= start.lengthOfMonth(); i++) {
        LocalDate date = LocalDate.of(year, month, i);
        double amount = dailyTotals.getOrDefault(date, 0.0);

        result.add(new HeatmapDto(date, amount));
    }

    return result;
}

    @Override
    // 💾 SAVE BUDGET
    public String setBudget(BudgetDto dto) {

        User user = getCurrentUser();

        Budget budget = budgetRepository
                .findByUserAndMonthAndYear(user, dto.getMonth(), dto.getYear())
                .orElse(new Budget());

        budget.setUser(user);
        budget.setMonth(dto.getMonth());
        budget.setYear(dto.getYear());
        budget.setAmount(dto.getAmount());

        budgetRepository.save(budget);

        return "Budget saved successfully";
    }

    @Override
// 📊 CATEGORY-WISE SPENDING (scoped to selected month/year)
    public Map<String, Double> getCategoryWise(int month, int year) {

        User user = getCurrentUser();

        List<Object[]> rows = expenseRepository.getCategoryWiseByUserAndMonth(user, month, year);

        return rows.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).doubleValue()
                ));
    }


}






