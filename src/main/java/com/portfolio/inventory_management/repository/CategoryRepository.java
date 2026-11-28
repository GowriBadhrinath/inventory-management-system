package com.portfolio.inventory_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.inventory_management.entity.Category;

/*
Instead of writing SQL queries manually for every operation, Spring Data JPA provides methods such as:
- save() — insert or update a category
- findAll() — retrieve all categories
- findById() — retrieve a category by ID
- delete() — delete a category
We'll use Spring Data JPA to handle these database operations for us.
*/

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByCategoryName(String categoryName);


}