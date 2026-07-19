package com.crudapplication.pecm.mapper;

import com.crudapplication.pecm.dto.CategoryDto;
import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.entity.User;

public class CategoryMapper {


//    map category Jpa entity to CategoryDto
public static CategoryDto mapToCategoryDto(Category category) {
    return new CategoryDto(
            category.getId(),
            category.getName(),
            category.getDescription()
    );
}


//    map categoryDto to categoryJpa entity
    public static Category maptoCategory(CategoryDto categoryDto, User user){
        return new Category(
                user,
                categoryDto.getId(),
                categoryDto.getName(),
                categoryDto.getDescription()
        );
    }


}
