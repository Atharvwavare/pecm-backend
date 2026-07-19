package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.IncomeDto;
import com.crudapplication.pecm.entity.Income;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.IncomeRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/income")
@AllArgsConstructor
public class IncomeController {
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping("/add")
    public Income addIncome(@RequestBody IncomeDto dto){
        User user = getCurrentUser();

        // Check if income already exists for this month/year
        Income income = incomeRepository.findByUserAndMonthAndYear(user,dto.getMonth(),dto.getYear())
                .orElse(new Income());

        income.setUser(user);
        income.setAmount(dto.getAmount());
        // Save as first day of month
        income.setIncomeDate(java.time.LocalDate.of(dto.getYear(), dto.getMonth(), 1));

        return incomeRepository.save(income);
    }

    @GetMapping("/monthly")
    public Double getMonthlyIncome(@RequestParam int month, @RequestParam int year) {
        return incomeRepository.getMonthlyIncome(getCurrentUser(), month, year);
    }
}
