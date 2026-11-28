package com.portfolio.inventory_management.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.Category;
import com.portfolio.inventory_management.repository.CategoryRepository;
import com.portfolio.inventory_management.repository.ProductRepository;

/*
Business Logic:
Create duplicate category ->	Returns 409 Conflict
Get nonexistent category ->	Returns 404 Not Found
Update category name to an existing name ->	Returns 409 Conflict
Delete category with assigned products -> Returns 409 Conflict
Delete category with no assigned products -> Deletes successfully


*/

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository,
                          ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // Create a category
    public Category addCategory(Category category) {

        if (categoryRepository.existsByCategoryName(category.getCategoryName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        return categoryRepository.save(category);
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by ID
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with ID: " + id
                ));
    }

    // Update category
    public Category updateCategory(Long id, Category updatedCategory) {

        Category existingCategory = getCategoryById(id);

        String newName = updatedCategory.getCategoryName();

        if (!existingCategory.getCategoryName().equalsIgnoreCase(newName)
                && categoryRepository.existsByCategoryName(newName)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        existingCategory.setCategoryName(newName);
        existingCategory.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(existingCategory);
    }

    // Delete category
    public void deleteCategory(Long id) {

        Category existingCategory = getCategoryById(id);

        long productCount = productRepository.countByCategoryId(id);

        if (productCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete category because products are assigned to it"
            );
        }

        categoryRepository.delete(existingCategory);
    }
}