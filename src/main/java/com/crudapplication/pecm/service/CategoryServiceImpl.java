package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.CategoryDto;
import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.entity.Expense;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.exception.ResourceNotFoundException;
import com.crudapplication.pecm.mapper.CategoryMapper;
import com.crudapplication.pecm.repository.CategoryRepository;
import com.crudapplication.pecm.repository.ExpenseRepository;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

//it tells Spring container to create bean for CategoryServiceImpl class
@Service
@AllArgsConstructor
public class
CategoryServiceImpl implements CategoryService{
    private CategoryRepository categoryRepository;
    private UserRepository userRepository;
    private ExpenseRepository expenseRepository;


    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        User user  = getLoggedInUser();
        Category category = CategoryMapper.maptoCategory(categoryDto,user);

        category.setUser(user);

        Category savedCategory = categoryRepository.save(category);
        return CategoryMapper.mapToCategoryDto(savedCategory);
    }

    @Override
    public CategoryDto getCategoryById(Long categoryId) {
        User user = getLoggedInUser();
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Category is Not exists  With given Id"+categoryId));
        if (!category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        return CategoryMapper.mapToCategoryDto(category);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        User user = getLoggedInUser();
        List<Category> categories = categoryRepository.findByUser(user);
        return categories.stream().map(CategoryMapper::mapToCategoryDto)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDto updateCategory(Long categoryId, CategoryDto updateCategory) {
        User user = getLoggedInUser();
        Category category =  categoryRepository.findById(categoryId).orElseThrow(
                ()->new ResourceNotFoundException("Category  is not exists with given ID"+categoryId));
        if (!category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }
        category.setName(updateCategory.getName());
        category.setDescription(updateCategory.getDescription());
        Category updateCategoryObj = categoryRepository.save(category);
        return CategoryMapper.mapToCategoryDto(updateCategoryObj);
    }

    @Override
    public void deleteCategory(Long categoryId) {

        User user = getLoggedInUser();
        Category category =  categoryRepository.findById(categoryId).orElseThrow(
                ()->new ResourceNotFoundException("Category  is not exists with given ID"+categoryId));
        if (!category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        // Cascade delete: remove all expenses under this category first
        List<Expense> linkedExpenses = expenseRepository.findByCategoryIdAndUser(categoryId, user);
        if (!linkedExpenses.isEmpty()) {
            expenseRepository.deleteAll(linkedExpenses);
        }

        categoryRepository.deleteById(categoryId);
    }

    private User getLoggedInUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }


}