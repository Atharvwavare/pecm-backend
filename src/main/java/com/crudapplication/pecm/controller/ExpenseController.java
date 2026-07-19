package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.CategoryDto;
import com.crudapplication.pecm.dto.ExpenseDto;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.service.ExpenseService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@AllArgsConstructor
@RestController
//Enable CORS configuration
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/expenses")
public class ExpenseController {

    private ExpenseService expenseService;


//    Build Add Expense REST API
    @PostMapping
    public ResponseEntity<ExpenseDto> createExpense(@RequestBody ExpenseDto expenseDto){
         ExpenseDto savedExpense =  expenseService.createExpense(expenseDto);
         return new ResponseEntity<>(savedExpense, HttpStatus.CREATED);
    }


//    Build Get Expense REST API
    @GetMapping("{id}")
    public  ResponseEntity<ExpenseDto> getExpenseById(@PathVariable("id") Long expenseId){
       ExpenseDto expenseDto =  expenseService.getExpenseById(expenseId);
        return new ResponseEntity<>(expenseDto,HttpStatus.OK);
    }

    //    Build Get AllE Expense REST API

    @GetMapping
    public  ResponseEntity<List<ExpenseDto>> getAllExpenses(){
        List<ExpenseDto> expenses = expenseService.getAllExpenses();
        return new ResponseEntity<>(expenses,HttpStatus.OK);
    }

    //Build Update REST API
    @PutMapping("{id}")
    public ResponseEntity<ExpenseDto> updateExpense(@PathVariable("id") Long expenseId,
                                                      @RequestBody  ExpenseDto updatedExpense){
         ExpenseDto expense = expenseService.updateExpense(expenseId,updatedExpense);
        return  new ResponseEntity<>(expense,HttpStatus.OK);
    }

    //Build Delete REST API
    @DeleteMapping("{id}") //UI template variable
    public ResponseEntity<String>deleteExpense(@PathVariable("id") Long expenseId){
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.ok("Expense Deleted Successfully");
    }

    // Get expenses by category
    @GetMapping("/category/{id}")
    public ResponseEntity<List<ExpenseDto>> getExpensesByCategoryId(
            @PathVariable("id") Long categoryId){
        List<ExpenseDto> expenses = expenseService.getExpensesByCategoryId(categoryId);
        return ResponseEntity.ok(expenses);
    }

}
