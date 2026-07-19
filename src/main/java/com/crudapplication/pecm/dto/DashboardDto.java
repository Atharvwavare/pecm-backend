package com.crudapplication.pecm.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardDto {

    private double totalExpenses;
    private double monthlyExpenses;
    private long categoryCount;
    private double avgPerDay;

    private List<ExpenseDto> recentExpenses;
    private List<CategorySummaryDto>topCategories;
}
