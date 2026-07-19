package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.CategorySummaryDto;
import com.crudapplication.pecm.dto.DashboardDto;
import com.crudapplication.pecm.dto.ExpenseDto;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.mapper.ExpenseMapper;
import com.crudapplication.pecm.repository.CategoryRepository;
import com.crudapplication.pecm.repository.ExpenseRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class DashboardServiceImpl  implements DashboardService{

    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private UserRepository userRepository;
    @Override
    public DashboardDto getDashboardData(int month,int year) {

        User user = getLoggedInUser();
        List<Object[]> sumsResult = expenseRepository.getTotalAndMonthlySum(user, month, year);
        Object[] sums = sumsResult.get(0);
        double total = ((Number) sums[0]).doubleValue();
        double monthly = ((Number) sums[1]).doubleValue();
        long categoryCount = categoryRepository.countByUser(user);

        int daysInMonth = LocalDate.of(year, month, 1).lengthOfMonth();
        double avgPerDay = monthly == 0 ? 0 : monthly / daysInMonth;

        List<ExpenseDto> recentExpenses =
                expenseRepository.findTop5ByUserOrderByExpenseDateDesc(user)
                        .stream()
                        .map(ExpenseMapper::mapToExpenseDto)
                        .toList();


        // 🔥 Top categories (NEW)
        List<CategorySummaryDto> topCategories =
                expenseRepository.getTopCategoriesByUserAndMonth(user, month, year)
                        .stream()
                        .map(obj -> new CategorySummaryDto(
                                (String) obj[0],
                                ((Number) obj[1]).doubleValue()
                        ))
                        .limit(6)
                        .toList();


        return new DashboardDto(
                total,
                monthly,
                categoryCount,
                avgPerDay,
                recentExpenses,
                topCategories
        );
    }

    private User getLoggedInUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
