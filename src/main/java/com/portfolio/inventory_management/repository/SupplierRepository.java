
package com.portfolio.inventory_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.portfolio.inventory_management.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsByEmail(String email);

}
