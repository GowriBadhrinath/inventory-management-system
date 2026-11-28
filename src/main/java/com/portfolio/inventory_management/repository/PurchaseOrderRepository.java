
package com.portfolio.inventory_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.portfolio.inventory_management.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
}
