package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BudgetAnalyticsDto {

    private double totalBudget;       // instead of budget
    private double totalSpent;        // instead of currentSpend
    private double projectedSpend;
    private String riskLevel; // SAFE, WARNING, HIGH_RISK
}
