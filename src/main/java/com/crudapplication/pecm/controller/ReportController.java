package com.crudapplication.pecm.controller;


import com.crudapplication.pecm.dto.CategoryReportDto;
import com.crudapplication.pecm.dto.DailyBreakDownDto;
import com.crudapplication.pecm.dto.MonthlySummaryDto;
import com.crudapplication.pecm.dto.MonthlyTrendDto;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.service.ExpenseService;
import com.crudapplication.pecm.service.ReportService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin("http://localhost:5173")
@RequestMapping("/api/reports")
@AllArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ExpenseService expenseService;

    @GetMapping("/monthly-summary")
    public MonthlySummaryDto getMonthlySummary(
            @RequestParam int month,
            @RequestParam int year) {
        return reportService.getMonthlySummary(month, year);
    }

    @GetMapping("/category-wise")
    public List<CategoryReportDto> getCategoryReport(
            @RequestParam int month,
            @RequestParam int year) {
        return reportService.getCategoryReport(month, year);
    }

    @GetMapping("/monthly-trend")
    public List<MonthlyTrendDto> getMonthlyTrend() {
        return reportService.getLastSixMonthsTrend();
    }

    @GetMapping("/daily")
    public ResponseEntity<List<DailyBreakDownDto>> getDailyBreakDown(
            @RequestParam int month,
            @RequestParam int year) {

        return ResponseEntity.ok(
                reportService.getDailyBreakDown(month, year)
        );
    }

    @GetMapping("/monthly-spending")
    public ResponseEntity<List<Map<String, Object>>> getMonthlySpending() {
        return ResponseEntity.ok(reportService.getMonthlySpending());
    }

}


