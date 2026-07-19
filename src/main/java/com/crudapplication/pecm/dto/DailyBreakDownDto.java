package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class DailyBreakDownDto {
    private LocalDate date;
    private double totalAmount;
    private double dailyBudget;
    private List<DailyExpenseItemDto> items;
}


