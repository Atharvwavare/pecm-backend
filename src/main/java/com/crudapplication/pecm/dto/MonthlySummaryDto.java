package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MonthlySummaryDto {
    private Double totalExpense;
    private Long totalCategories;
    private Double highestSpendingDay;
    private String mostUsedCategory;
}
