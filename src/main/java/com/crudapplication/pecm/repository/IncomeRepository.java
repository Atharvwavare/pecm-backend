package com.crudapplication.pecm.repository;

import com.crudapplication.pecm.entity.Income;
import com.crudapplication.pecm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface IncomeRepository  extends JpaRepository<Income,Long> {
    @Query("""
        SELECT COALESCE(SUM(i.amount), 0)
        FROM Income i
        WHERE i.user = :user
        AND MONTH(i.incomeDate) = :month
        AND YEAR(i.incomeDate) = :year
    """)
    Double getMonthlyIncome(User user, int month, int year);

    @Query("""
    SELECT i
    FROM Income i
    WHERE i.user = :user
    AND MONTH(i.incomeDate) = :month
    AND YEAR(i.incomeDate) = :year
""")
    Optional<Income> findByUserAndMonthAndYear(User user, int month, int year);
}
