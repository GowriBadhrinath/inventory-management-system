

package com.portfolio.inventory_management.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.exception.DuplicateResourceException;
import com.portfolio.inventory_management.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Helper method to create a sample product
    private Product createSampleProduct() {

        Product product = new Product();

        product.setProductId(1L);
        product.setSku("TEST-001");
        product.setProductName("Test Keyboard");
        product.setDescription("Mechanical keyboard");
        product.setPrice(new BigDecimal("50.00"));
        product.setStockQuantity(10);
        product.setReorderLevel(2);
        product.setCategoryId(1L);
        product.setSupplierId(1L);

        return product;
    }

    /*
     * TEST 1: Successfully Add Product
     *
     * Verifies that a product with a unique SKU
     * is successfully saved.
     */
    @Test
    void testAddProduct() {

        Product product = createSampleProduct();

        when(productRepository.existsBySku("TEST-001"))
                .thenReturn(false);

        when(productRepository.save(product))
                .thenReturn(product);

        Product savedProduct = productService.addProduct(product);

        assertNotNull(savedProduct);
        assertEquals("TEST-001", savedProduct.getSku());

        verify(productRepository).save(product);
    }

    /*
     * TEST 2: Add Product with Duplicate SKU
     *
     * Verifies that adding a product with an existing
     * SKU throws DuplicateResourceException.
     */
    @Test
    void testAddProductWithDuplicateSku() {

        Product product = createSampleProduct();

        when(productRepository.existsBySku("TEST-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.addProduct(product)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    /*
     * TEST 3: Successfully Retrieve All Products
     *
     * Verifies that all products are returned
     * from the repository.
     */
    @Test
    void testGetAllProducts() {

        Product product = createSampleProduct();

        when(productRepository.findAll())
                .thenReturn(java.util.List.of(product));

        var products = productService.getAllProducts();

        assertEquals(1, products.size());
        assertEquals("TEST-001", products.get(0).getSku());

        verify(productRepository).findAll();
    }

    /*
     * TEST 4: Successfully Retrieve Product by ID
     *
     * Verifies that an existing product is returned.
     */
    @Test
    void testGetProductById() {

        Product product = createSampleProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        assertEquals("TEST-001", result.getSku());

        verify(productRepository).findById(1L);
    }

    /*
     * TEST 5: Successfully Update Product
     *
     * Verifies that an existing product can be updated
     * without triggering a duplicate SKU exception.
     */
    @Test
    void testUpdateProduct() {

        Product existingProduct = createSampleProduct();
        Product updatedProduct = createSampleProduct();

        updatedProduct.setProductName("Updated Keyboard");
        updatedProduct.setPrice(new BigDecimal("75.00"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsBySkuAndProductIdNot(
                "TEST-001", 1L))
                .thenReturn(false);

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        Product result = productService.updateProduct(1L, updatedProduct);

        assertEquals("Updated Keyboard", result.getProductName());
        assertEquals(new BigDecimal("75.00"), result.getPrice());

        verify(productRepository).save(existingProduct);
    }

    /*
     * TEST 6: Update Product with Duplicate SKU
     *
     * Verifies that updating a product with an SKU
     * already assigned to another product is rejected.
     */
    @Test
    void testUpdateProductWithDuplicateSku() {

        Product existingProduct = createSampleProduct();
        Product updatedProduct = createSampleProduct();

        updatedProduct.setSku("OTHER-001");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsBySkuAndProductIdNot(
                "OTHER-001", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.updateProduct(1L, updatedProduct)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    /*
     * TEST 7: Successfully Delete Product
     *
     * Verifies that an existing product is deleted.
     */
    @Test
    void testDeleteProduct() {

        Product product = createSampleProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }

    /*
     * TEST 8: Paginated Product Retrieval
     *
     * Verifies that the service delegates paginated
     * retrieval to the repository.
     */
    @Test
    void testGetProductsWithPagination() {

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 5);

        org.springframework.data.domain.Page<Product> expectedPage =
                new org.springframework.data.domain.PageImpl<>(
                        java.util.List.of(createSampleProduct()),
                        pageable,
                        1
                );

        when(productRepository.findAll(pageable))
                .thenReturn(expectedPage);

        var result = productService.getProductsWithPagination(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        verify(productRepository).findAll(pageable);
    }
}
