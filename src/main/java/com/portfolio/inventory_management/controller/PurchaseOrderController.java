
package com.portfolio.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.service.PurchaseOrderService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    // Create a purchase order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder addPurchaseOrder(
            @RequestBody PurchaseOrder purchaseOrder) {

        return purchaseOrderService.addPurchaseOrder(purchaseOrder);
    }

    // Get all purchase orders
    @GetMapping
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderService.getAllPurchaseOrders();
    }

    // Get purchase order by ID
    @GetMapping("/{id}")
    public PurchaseOrder getPurchaseOrderById(@PathVariable Long id) {
        return purchaseOrderService.getPurchaseOrderById(id);
    }

    // Update a purchase order
    @PutMapping("/{id}")
    public PurchaseOrder updatePurchaseOrder(
            @PathVariable Long id,
            @RequestBody PurchaseOrder purchaseOrder) {

        return purchaseOrderService.updatePurchaseOrder(id, purchaseOrder);
    }

    // Delete a purchase order
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePurchaseOrder(@PathVariable Long id) {
        purchaseOrderService.deletePurchaseOrder(id);
    }

    //Stock transaction
    // Place a purchase order
    @PutMapping("/{id}/place")
    public PurchaseOrder placePurchaseOrder(@PathVariable Long id) {
        return purchaseOrderService.placePurchaseOrder(id);
    }

}
