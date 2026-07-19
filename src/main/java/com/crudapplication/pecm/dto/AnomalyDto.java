package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AnomalyDto {
    private String category;
    private double currentAmount;        // Add this
    private double percentageIncrease;
    private String message;

}
