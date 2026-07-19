package com.crudapplication.pecm.repository;

import com.crudapplication.pecm.entity.Budget;
import com.crudapplication.pecm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BudgetRepository  extends JpaRepository<Budget,Long> {

    Optional<Budget> findByUserAndMonthAndYear(User user, int month, int year);
}
