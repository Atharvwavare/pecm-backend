    package com.crudapplication.pecm.repository;

    import com.crudapplication.pecm.dto.CategoryReportDto;
    import com.crudapplication.pecm.dto.MonthlyTrendDto;
    import com.crudapplication.pecm.entity.Expense;
    import com.crudapplication.pecm.entity.User;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;

    import java.time.LocalDate;
    import java.util.List;

    public interface ExpenseRepository extends JpaRepository<Expense,Long> {

        // Spring Data JPA auto-generates query
        List<Expense> findByCategoryIdAndUser(Long categoryId, User user);


        // 1️ Total expenses (SUM)
        @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e where e.user = :user")
        double sumAllExpensesByUser(@Param("user") User user);

        // 2 Current month expenses
        @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
    """)
        double sumExpensesByUserAndMonth(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );



        @Query("""
    SELECT e.category.name, SUM(e.amount)
    FROM Expense e
    WHERE e.user = :user
    AND MONTH(e.expenseDate) = :month
    AND YEAR(e.expenseDate) = :year
    GROUP BY e.category.name
""")
        List<Object[]> getCategoryWiseByUserAndMonth(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );


        // Combines total + monthly sum in ONE query instead of two
        @Query("""
    SELECT 
        COALESCE(SUM(e.amount), 0),
        COALESCE(SUM(CASE WHEN MONTH(e.expenseDate) = :month AND YEAR(e.expenseDate) = :year 
                          THEN e.amount ELSE 0 END), 0)
    FROM Expense e
    WHERE e.user = :user
""")
        List<Object[]> getTotalAndMonthlySum(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );

        @Query("""
        SELECT e.category.name, SUM(e.amount)
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
        GROUP BY e.category.name
        ORDER BY SUM(e.amount) DESC
    """)
        List<Object[]> getTopCategoriesByUserAndMonth(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );

        @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
    """)
        double getTotalExpenseByUser(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );

        @Query("""
        SELECT COUNT(DISTINCT e.category.id)
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
    """)
        Long getTotalCategoriesByUser(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );

        @Query("""
        SELECT SUM(e.amount)
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
        GROUP BY e.expenseDate
        ORDER BY SUM(e.amount) DESC
    """)
        List<Double> getDailyTotalsByUser(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );


        @Query("""
        SELECT e.category.name
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
        GROUP BY e.category.name
        ORDER BY COUNT(e.id) DESC
    """)
        List<String> getMostUsedCategoryByUser(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );


        @Query("""
        SELECT new com.crudapplication.pecm.dto.CategoryReportDto(
            e.category.name,
            SUM(e.amount)
        )
        FROM Expense e
        WHERE e.user = :user
        AND MONTH(e.expenseDate) = :month
        AND YEAR(e.expenseDate) = :year
        GROUP BY e.category.name
    """)
        List<CategoryReportDto> getCategoryReportByUser(
                @Param("user") User user,
                @Param("month") int month,
                @Param("year") int year
        );


        @Query("""
        SELECT new com.crudapplication.pecm.dto.MonthlyTrendDto(
            MONTH(e.expenseDate),
            SUM(e.amount)
        )
        FROM Expense e
        WHERE e.user = :user
        AND e.expenseDate >= :startDate
        GROUP BY MONTH(e.expenseDate)
        ORDER BY MONTH(e.expenseDate)
    """)
        List<MonthlyTrendDto> getMonthlyTrendByUser(
                @Param("user") User user,
                @Param("startDate") LocalDate startDate
        );



        @Query(value = """
    SELECT 
        MONTH(e.expense_date) AS month,
        SUM(e.amount) AS total
    FROM expenses e
    WHERE e.user_id = :userId
    GROUP BY YEAR(e.expense_date), MONTH(e.expense_date)
    ORDER BY YEAR(e.expense_date), MONTH(e.expense_date)
""",
                nativeQuery = true)
        List<Object[]> getMonthlySpendingByUser(@Param("userId") Long userId);

        List<Expense> findByUserAndExpenseDate(User user, LocalDate expenseDate);

        // 3 Last 5 Expense
        List<Expense> findTop5ByUserOrderByExpenseDateDesc(User user);
        List<Expense> findByUser(User user);
        @Query("""
SELECT e FROM Expense e
WHERE e.user.id = :userId
AND e.expenseDate BETWEEN :startDate AND :endDate
""")
        List<Expense> findByUserIdAndExpenseDateBetween(
                @Param("userId") Long userId,
                @Param("startDate") LocalDate startDate,
                @Param("endDate") LocalDate endDate
        );
    }
