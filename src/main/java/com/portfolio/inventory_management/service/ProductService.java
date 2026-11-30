
package com.portfolio.inventory_management.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.exception.DuplicateResourceException;
import com.portfolio.inventory_management.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {

        if (productRepository.existsBySku(product.getSku())) {
            throw new DuplicateResourceException(
                    "Product with SKU " + product.getSku() + " already exists"
            );
        }

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    } 

    public Page<Product> getProductsWithPagination(Pageable pageable) {
    return productRepository.findAll(pageable);
    }


    // Get a product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));
    }

    // Update an existing product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = getProductById(id);

        if (productRepository.existsBySkuAndProductIdNot(
                updatedProduct.getSku(), id)) {
            throw new DuplicateResourceException(
                    "Product with SKU " + updatedProduct.getSku() + " already exists"
            );
        }

        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setProductName(updatedProduct.getProductName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStockQuantity(updatedProduct.getStockQuantity());
        existingProduct.setReorderLevel(updatedProduct.getReorderLevel());
        existingProduct.setCategoryId(updatedProduct.getCategoryId());
        existingProduct.setSupplierId(updatedProduct.getSupplierId());

        return productRepository.save(existingProduct);
    }

    // Delete a product by ID
    public void deleteProduct(Long id) {
        Product existingProduct = getProductById(id);
        productRepository.delete(existingProduct);
    }
}
