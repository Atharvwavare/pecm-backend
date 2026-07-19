package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.AnomalyDto;
import com.crudapplication.pecm.dto.BudgetAnalyticsDto;
import com.crudapplication.pecm.dto.BurnSavingsDto;
import com.crudapplication.pecm.dto.CategoryComparisonDto;

import java.util.List;

public interface AnalyticsService {
    BudgetAnalyticsDto getBudgetAnalytics(int month, int year);

    BurnSavingsDto getBurnAndSavings(int month, int year);

    List<CategoryComparisonDto> getCategoryComparison(int month, int year);

    List<AnomalyDto> detectAnomalies(int month, int year);
}
