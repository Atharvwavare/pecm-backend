package com.crudapplication.pecm.repository;

import com.crudapplication.pecm.entity.Category;
import com.crudapplication.pecm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


//extends it from JpaRepository
// two parameters
// first parameter = type of Entity
// second parameter = type of primary key

public interface CategoryRepository extends JpaRepository<Category,Long> {

    List<Category> findByUser(User user);
    long countByUser(User user);

}
