package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.CategoryDto;
import com.crudapplication.pecm.dto.ExpenseDto;
import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
// this annotation is capable to handle HTTP requests
@RestController

//Enable CORS configuration
@CrossOrigin(origins = "http://localhost:5173")

//this annotation used to define base url for all REST API
@RequestMapping("/api/categories")
public class CategoryController {

    private CategoryService categoryService;

    //Build Add Category REST API

    @PostMapping
//    ResponseEntity is generic class it accepts a type = CategoryDto
//    @RequestBody extracts JSON from HTTP requests and convert into CategoryDto java object
    public ResponseEntity<CategoryDto>createCategory(@RequestBody CategoryDto categoryDto ){
        CategoryDto  savedCategory = categoryService.createCategory(categoryDto);
        return new ResponseEntity<>(savedCategory, HttpStatus.CREATED);
    }


    //    Build Get Category REST API
    @GetMapping("{id}")
    public  ResponseEntity<CategoryDto> getCategoryById(@PathVariable("id") Long categoryId){
        CategoryDto categoryDto =  categoryService.getCategoryById(categoryId);
        return new ResponseEntity<>(categoryDto,HttpStatus.OK);
    }

    //    Build Get All Category REST API
   @GetMapping
    public  ResponseEntity<List<CategoryDto>> getAllCategories(){
        List<CategoryDto> categories = categoryService.getAllCategories();
        return new ResponseEntity<>(categories,HttpStatus.OK);
    }
    //Build Update  REST API
    @PutMapping("{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable("id") Long categoryId,
                                                      @RequestBody CategoryDto updatedCategory){
         CategoryDto category = categoryService.updateCategory(categoryId,updatedCategory);
        return  new  ResponseEntity<>(category,HttpStatus.OK);
    }

    //Build Delete REST API
    @DeleteMapping("{id}") //UI template variable
    public ResponseEntity<String>deleteCategory(@PathVariable("id") Long categoryId){
           categoryService.deleteCategory(categoryId);
            return ResponseEntity.ok("Category Deleted Successfully");
    }
}
