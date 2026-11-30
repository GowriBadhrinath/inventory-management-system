package com.portfolio.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody Product product) {
        return productService.addProduct(product);
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
    return productService.getProductById(id);
    }
   
    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
           @Valid @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Delete product
@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deleteProduct(@PathVariable Long id) {
    productService.deleteProduct(id);
}

@GetMapping("/paged")
public Page<Product> getProductsWithPagination(
        @PageableDefault(size = 5, sort = "productId")
        Pageable pageable) {

    return productService.getProductsWithPagination(pageable);
}

}
