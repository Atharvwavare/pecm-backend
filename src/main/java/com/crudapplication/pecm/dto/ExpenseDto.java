package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor

public class ExpenseDto {

    private Long id;
    private String title;
    private double amount;
    private LocalDate expenseDate;

    // we only pass categoryId in DTO (BEST PRACTICE)
    private Long categoryId;

    private String categoryName;

    // Custom constructor
    public ExpenseDto(Long id,
                      String title,
                      double amount,
                      LocalDate expenseDate,
                      Long categoryId,
                      String categoryName) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }
}
