
package com.portfolio.inventory_management.controller;

import com.portfolio.inventory_management.entity.Category;
import com.portfolio.inventory_management.service.CategoryService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    // Creates a sample category for the tests.
    private Category createCategory() {
        Category category = new Category();
        category.setCategoryId(1L);
        category.setCategoryName("Electronics");
        category.setDescription("Electronic products");

        return category;
    }

    // 1. Test POST /api/categories
    // A category should be created with HTTP 201.
    @Test
    void addCategory_shouldReturnCreated() throws Exception {

        Category category = createCategory();

        when(categoryService.addCategory(any(Category.class)))
                .thenReturn(category);

        mockMvc.perform(post("/api/categories")
                .contentType("application/json")
                .content("""
                    {
                        "categoryName": "Electronics",
                        "description": "Electronic products"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName").value("Electronics"));

        verify(categoryService, times(1))
                .addCategory(any(Category.class));
    }

    // 2. Test GET /api/categories
    // Should return all categories.
    @Test
    void getAllCategories_shouldReturnCategoryList() throws Exception {

        Category category = createCategory();

        when(categoryService.getAllCategories())
                .thenReturn(List.of(category));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Electronics"));

        verify(categoryService, times(1)).getAllCategories();
    }

    // 3. Test GET /api/categories/{id}
    // Should return the category matching the requested ID.
    @Test
    void getCategoryById_shouldReturnCategory() throws Exception {

        Category category = createCategory();

        when(categoryService.getCategoryById(1L))
                .thenReturn(category);

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName").value("Electronics"));

        verify(categoryService, times(1)).getCategoryById(1L);
    }

    // 4. Test PUT /api/categories/{id}
    // Should return the updated category.
    @Test
    void updateCategory_shouldReturnUpdatedCategory() throws Exception {

        Category category = createCategory();
        category.setCategoryName("Home Appliances");

        when(categoryService.updateCategory(eq(1L), any(Category.class)))
                .thenReturn(category);

        mockMvc.perform(put("/api/categories/1")
                .contentType("application/json")
                .content("""
                    {
                        "categoryName": "Home Appliances",
                        "description": "Home appliance products"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryName").value("Home Appliances"));

        verify(categoryService, times(1))
                .updateCategory(eq(1L), any(Category.class));
    }

    // 5. Test DELETE /api/categories/{id}
    // Successful deletion should return HTTP 204.
    @Test
    void deleteCategory_shouldReturnNoContent() throws Exception {

        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).deleteCategory(1L);
    }
}
