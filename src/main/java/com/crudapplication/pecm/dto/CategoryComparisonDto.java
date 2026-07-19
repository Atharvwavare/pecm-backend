package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryComparisonDto {
    private String category;
    private double currentMonth;
    private double previousMonth;
    private double percentageChange;
}
