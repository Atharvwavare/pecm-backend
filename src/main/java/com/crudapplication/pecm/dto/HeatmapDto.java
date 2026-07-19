package com.crudapplication.pecm.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HeatmapDto {
    private LocalDate date;     // ✅ rename
    private double amount;
}
