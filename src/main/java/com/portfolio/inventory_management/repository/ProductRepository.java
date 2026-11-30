package com.portfolio.inventory_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.portfolio.inventory_management.entity.Product;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

            //category ID 1 has 5 products, this method returns 5.
            long countByCategoryId(Long categoryId);

            //counts products assigned to a supplier.
            long countBySupplierId(Long id);

            boolean existsBySku(String sku);

        boolean existsBySkuAndProductIdNot(String sku, Long productId);

}
