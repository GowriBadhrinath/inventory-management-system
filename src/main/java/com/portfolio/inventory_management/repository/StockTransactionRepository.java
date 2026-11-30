
package com.portfolio.inventory_management.repository;

import com.portfolio.inventory_management.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransactionRepository
        extends JpaRepository<StockTransaction, Long> {
}
