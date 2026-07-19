package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.CategoryReportDto;
import com.crudapplication.pecm.dto.DailyBreakDownDto;
import com.crudapplication.pecm.dto.MonthlySummaryDto;
import com.crudapplication.pecm.dto.MonthlyTrendDto;
import com.crudapplication.pecm.entity.Expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {

    MonthlySummaryDto getMonthlySummary(int month, int year);

    List<CategoryReportDto> getCategoryReport(int month, int year);

    List<MonthlyTrendDto> getLastSixMonthsTrend();

    List<DailyBreakDownDto> getDailyBreakDown(int month, int year);
    List<Map<String, Object>> getMonthlySpending();

}
