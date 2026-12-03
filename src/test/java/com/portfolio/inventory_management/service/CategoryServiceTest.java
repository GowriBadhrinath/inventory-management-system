
package com.portfolio.inventory_management.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.Category;
import com.portfolio.inventory_management.repository.CategoryRepository;
import com.portfolio.inventory_management.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Helper method to create a sample category for testing.
    private Category createSampleCategory() {
        Category category = new Category();
        category.setCategoryId(1L);
        category.setCategoryName("Electronics");
        category.setDescription("Electronic products");
        return category;
    }

    /*
     * TEST 1: Successfully Add Category
     * Verifies that a category is saved when its name does not already exist.
     */
    @Test
    void testAddCategory() {
        Category category = createSampleCategory();

        when(categoryRepository.existsByCategoryName("Electronics"))
                .thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);

        Category result = categoryService.addCategory(category);

        assertNotNull(result);
        assertEquals("Electronics", result.getCategoryName());

        verify(categoryRepository).existsByCategoryName("Electronics");
        verify(categoryRepository).save(category);
    }

    /*
     * TEST 2: Add Category with Duplicate Name
     * Verifies that adding an existing category name returns HTTP 409 Conflict.
     */
    @Test
    void testAddCategoryWithDuplicateName() {
        Category category = createSampleCategory();

        when(categoryRepository.existsByCategoryName("Electronics"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.addCategory(category)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(categoryRepository, never()).save(any(Category.class));
    }

    /*
     * TEST 3: Successfully Retrieve All Categories
     * Verifies that the service returns the categories from the repository.
     */
    @Test
    void testGetAllCategories() {
        Category category = createSampleCategory();

        when(categoryRepository.findAll())
                .thenReturn(List.of(category));

        List<Category> result = categoryService.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).getCategoryName());

        verify(categoryRepository).findAll();
    }

    /*
     * TEST 4: Successfully Retrieve Category by ID
     * Verifies that the requested category is returned when it exists.
     */
    @Test
    void testGetCategoryById() {
        Category category = createSampleCategory();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        Category result = categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getCategoryId());
        assertEquals("Electronics", result.getCategoryName());

        verify(categoryRepository).findById(1L);
    }

    /*
     * TEST 5: Retrieve Nonexistent Category
     * Verifies that retrieving a category that does not exist returns 404 Not Found.
     */
    @Test
    void testGetCategoryByIdNotFound() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.getCategoryById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    /*
     * TEST 6: Successfully Update Category
     * Verifies that the category name and description are updated.
     */
    @Test
    void testUpdateCategory() {
        Category existingCategory = createSampleCategory();

        Category updatedCategory = createSampleCategory();
        updatedCategory.setCategoryName("Computers");
        updatedCategory.setDescription("Computer-related products");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByCategoryName("Computers"))
                .thenReturn(false);
        when(categoryRepository.save(existingCategory))
                .thenReturn(existingCategory);

        Category result = categoryService.updateCategory(1L, updatedCategory);

        assertEquals("Computers", result.getCategoryName());
        assertEquals("Computer-related products", result.getDescription());

        verify(categoryRepository).save(existingCategory);
    }

    /*
     * TEST 7: Update Category with Duplicate Name
     * Verifies that changing a category name to one already in use
     * returns HTTP 409 Conflict.
     */
    @Test
    void testUpdateCategoryWithDuplicateName() {
        Category existingCategory = createSampleCategory();

        Category updatedCategory = createSampleCategory();
        updatedCategory.setCategoryName("Furniture");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByCategoryName("Furniture"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.updateCategory(1L, updatedCategory)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(categoryRepository, never()).save(any(Category.class));
    }

    /*
     * TEST 8: Update Category Without Changing Its Name
     * Verifies that updating the description while keeping the same name
     * is allowed, without checking for a duplicate name.
     */
    @Test
    void testUpdateCategoryWithoutChangingName() {
        Category existingCategory = createSampleCategory();

        Category updatedCategory = createSampleCategory();
        updatedCategory.setDescription("Updated electronics description");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(existingCategory))
                .thenReturn(existingCategory);

        Category result = categoryService.updateCategory(1L, updatedCategory);

        assertEquals("Electronics", result.getCategoryName());
        assertEquals("Updated electronics description", result.getDescription());

        verify(categoryRepository, never())
                .existsByCategoryName(anyString());
        verify(categoryRepository).save(existingCategory);
    }

    /*
     * TEST 9: Successfully Delete Category
     * Verifies that a category with no assigned products can be deleted.
     */
    @Test
    void testDeleteCategory() {
        Category category = createSampleCategory();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(productRepository.countByCategoryId(1L))
                .thenReturn(0L);

        assertDoesNotThrow(() -> categoryService.deleteCategory(1L));

        verify(categoryRepository).delete(category);
    }

    /*
     * TEST 10: Delete Category with Assigned Products
     * Verifies that deleting a category containing products returns
     * HTTP 409 Conflict and does not delete the category.
     */
    @Test
    void testDeleteCategoryWithAssignedProducts() {
        Category category = createSampleCategory();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(productRepository.countByCategoryId(1L))
                .thenReturn(3L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.deleteCategory(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    /*
     * TEST 11: Delete Nonexistent Category
     * Verifies that attempting to delete a category that does not exist
     * returns HTTP 404 Not Found.
     */
    @Test
    void testDeleteCategoryNotFound() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.deleteCategory(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productRepository, never()).countByCategoryId(anyLong());
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
