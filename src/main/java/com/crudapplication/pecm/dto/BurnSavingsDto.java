package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BurnSavingsDto {
    private double burnRate;       // daily average
    private double savingsRate;    // percentage
    private double income;         // total income
    private double totalSpent;     // total spent
    private double savings;        // income - totalSpent
}
