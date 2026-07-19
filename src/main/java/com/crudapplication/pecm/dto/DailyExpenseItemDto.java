package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyExpenseItemDto {
    private String title;
    private String categoryName;
    private double amount;
    private double percentage;
}
