
package com.portfolio.inventory_management.controller;

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.service.ProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    // Creates a sample product for use in the tests.
    private Product createProduct() {
        Product product = new Product();

        product.setProductId(1L);
        product.setSku("ELEC-001");
        product.setProductName("Laptop");
        product.setDescription("Test laptop");
        product.setPrice(new BigDecimal("750.00"));
        product.setStockQuantity(10);
        product.setReorderLevel(5);
        product.setCategoryId(1L);
        product.setSupplierId(1L);

        return product;
    }

    // 1. Test POST /api/products
    // A valid product should be created and return HTTP 201.
    @Test
    void addProduct_shouldReturnCreated() throws Exception {

        Product product = createProduct();

        when(productService.addProduct(any(Product.class)))
                .thenReturn(product);

        mockMvc.perform(post("/api/products")
                .contentType("application/json")
                .content("""
                    {
                        "sku": "ELEC-001",
                        "productName": "Laptop",
                        "description": "Test laptop",
                        "price": 750.00,
                        "stockQuantity": 10,
                        "reorderLevel": 5,
                        "categoryId": 1,
                        "supplierId": 1
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.sku").value("ELEC-001"))
                .andExpect(jsonPath("$.productName").value("Laptop"));

        verify(productService, times(1)).addProduct(any(Product.class));
    }

    // 2. Test POST /api/products
    // Missing required fields should return HTTP 400.
    @Test
    void addProduct_withInvalidData_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(post("/api/products")
                .contentType("application/json")
                .content("""
                    {
                        "sku": "",
                        "productName": "",
                        "price": 0,
                        "stockQuantity": -1,
                        "reorderLevel": 0,
                        "categoryId": 1,
                        "supplierId": 1
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    // 3. Test GET /api/products
    // Should return the complete product list.
    @Test
    void getAllProducts_shouldReturnProductList() throws Exception {

        Product product = createProduct();

        when(productService.getAllProducts())
                .thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].productName").value("Laptop"));

        verify(productService, times(1)).getAllProducts();
    }

    // 4. Test GET /api/products/{id}
    // Should return the product matching the requested ID.
    @Test
    void getProductById_shouldReturnProduct() throws Exception {

        Product product = createProduct();

        when(productService.getProductById(1L))
                .thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.productName").value("Laptop"));

        verify(productService, times(1)).getProductById(1L);
    }

    // 5. Test PUT /api/products/{id}
    // A valid update should return the updated product.
    @Test
    void updateProduct_shouldReturnUpdatedProduct() throws Exception {

        Product product = createProduct();
        product.setProductName("Updated Laptop");

        when(productService.updateProduct(eq(1L), any(Product.class)))
                .thenReturn(product);

        mockMvc.perform(put("/api/products/1")
                .contentType("application/json")
                .content("""
                    {
                        "sku": "ELEC-001",
                        "productName": "Updated Laptop",
                        "description": "Updated laptop",
                        "price": 800.00,
                        "stockQuantity": 15,
                        "reorderLevel": 5,
                        "categoryId": 1,
                        "supplierId": 1
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Updated Laptop"));

        verify(productService, times(1))
                .updateProduct(eq(1L), any(Product.class));
    }

    // 6. Test PUT /api/products/{id}
    // Invalid product data should return HTTP 400.
    @Test
    void updateProduct_withInvalidData_shouldReturnBadRequest() throws Exception {

        mockMvc.perform(put("/api/products/1")
                .contentType("application/json")
                .content("""
                    {
                        "sku": "",
                        "productName": "",
                        "price": -10,
                        "stockQuantity": -1,
                        "reorderLevel": 0,
                        "categoryId": 1,
                        "supplierId": 1
                    }
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    // 7. Test DELETE /api/products/{id}
    // Successful deletion should return HTTP 204.
    @Test
    void deleteProduct_shouldReturnNoContent() throws Exception {

        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1L);
    }

    // 8. Test GET /api/products/paged
    // Should return a page of products.
    @Test
    void getProductsWithPagination_shouldReturnPage() throws Exception {

        Product product = createProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 5),
                1
        );

        when(productService.getProductsWithPagination(any()))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/paged")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productName").value("Laptop"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService, times(1))
                .getProductsWithPagination(any());
    }
}
