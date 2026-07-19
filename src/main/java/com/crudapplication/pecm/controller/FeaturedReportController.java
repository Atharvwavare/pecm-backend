package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.BudgetDto;
import com.crudapplication.pecm.dto.BudgetForecastDto;
import com.crudapplication.pecm.dto.FinancialHealthScoreDto;
import com.crudapplication.pecm.dto.HeatmapDto;
import com.crudapplication.pecm.service.FeaturedReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin("http://localhost:5173")
@RequestMapping("/api/reports/featured")
@RequiredArgsConstructor
public class FeaturedReportController {

    private final FeaturedReportService featuredReportservice;

    @GetMapping("/insights")
    public ResponseEntity<List<String>> getInsights(@RequestParam int month,
                                                    @RequestParam int year) {
        return ResponseEntity.ok(featuredReportservice.generateSmartInsights(month,year));
    }

    @GetMapping("/forecast")
    public ResponseEntity<BudgetForecastDto> getForecast(@RequestParam int month,
                                                         @RequestParam int year) {
        return ResponseEntity.ok(featuredReportservice.getBudgetForecast(month,year));
    }

    @GetMapping("/score")
    public ResponseEntity<FinancialHealthScoreDto> getScore(@RequestParam int month,
                                                            @RequestParam int year) {
        return ResponseEntity.ok(featuredReportservice.getFinancialHealthScore(month,year));
    }

    @GetMapping("/heatmap")
    public ResponseEntity<List<HeatmapDto>> getHeatmap(@RequestParam int month,
                                                       @RequestParam int year) {
        return ResponseEntity.ok(featuredReportservice.getHeatmapData(month,year));
    }

    @PostMapping("/budget")
    public ResponseEntity<?> setBudget(@RequestBody BudgetDto dto) {
        return ResponseEntity.ok(featuredReportservice.setBudget(dto));
    }

    @GetMapping("/category")
    public ResponseEntity<Map<String, Double>> getCategoryWise(@RequestParam int month,
                                                               @RequestParam int year) {
        return ResponseEntity.ok(featuredReportservice.getCategoryWise(month, year));
    }
}
