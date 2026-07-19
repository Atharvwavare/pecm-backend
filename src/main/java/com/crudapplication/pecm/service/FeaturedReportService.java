package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.BudgetDto;
import com.crudapplication.pecm.dto.BudgetForecastDto;
import com.crudapplication.pecm.dto.FinancialHealthScoreDto;
import com.crudapplication.pecm.dto.HeatmapDto;

import java.util.List;
import java.util.Map;

public interface FeaturedReportService {

    List<String> generateSmartInsights(int month,int year);

    BudgetForecastDto getBudgetForecast(int month,int year);

    FinancialHealthScoreDto getFinancialHealthScore(int month,int year);

    List<HeatmapDto> getHeatmapData(int month,int year);

    String setBudget(BudgetDto dto);

    Map<String, Double> getCategoryWise(int month, int year);

}
