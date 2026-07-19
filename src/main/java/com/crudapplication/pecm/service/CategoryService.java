package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.CategoryDto;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CategoryDto categoryDto);

    CategoryDto getCategoryById(Long categoryId);

    List<CategoryDto> getAllCategories();

    CategoryDto updateCategory(Long categoryId , CategoryDto updateCategory);

    void deleteCategory(Long categoryId);


}
