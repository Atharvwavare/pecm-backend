package com.crudapplication.pecm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;


//All are inside the Lombok dependency
// import getter method for variables
@Getter
// import setter method for variables
@Setter
// import No argument constructor
@NoArgsConstructor
// import Parameterized constructor
@AllArgsConstructor

//Expense POJO class = make JPA entity
//use this annotation to specify class as a JPA entity
@Entity

//use this annotation te specify details
//name is the attribute ,where expenses is table name
@Table(name = "expenses")
public class  Expense {

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

     //Primary key
    @Id
    //Primary key generation strategy
    //it uses auto increment primary key feature
    //attribute = strategy
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


//  this annotation help tro explicitly gives column names to database
//  without it ,it takes same name as a variable for column name
    @Column(nullable = false,name = "title")
    private String title;

    @Column(nullable = false,name = "amount")
    private double amount;

    @Column(name = "expense_date")
    private LocalDate expenseDate;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @PrePersist
    public void setDateBeforeSave() {
        if (this.expenseDate == null) {
            this.expenseDate = LocalDate.now();
        }
    }
}
