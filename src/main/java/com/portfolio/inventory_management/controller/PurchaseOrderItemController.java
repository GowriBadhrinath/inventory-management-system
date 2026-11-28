
package com.portfolio.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.service.PurchaseOrderItemService;

@RestController
@RequestMapping("/api/purchase-orders/{purchaseOrderId}/items")
public class PurchaseOrderItemController {

    private final PurchaseOrderItemService purchaseOrderItemService;

    public PurchaseOrderItemController(
            PurchaseOrderItemService purchaseOrderItemService) {
        this.purchaseOrderItemService = purchaseOrderItemService;
    }

    // Add an item to a purchase order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrderItem addItem(
            @PathVariable Long purchaseOrderId,
            @RequestBody PurchaseOrderItem item) {

        return purchaseOrderItemService.addItem(purchaseOrderId, item);
    }

    // Get all items for a purchase order
    @GetMapping
    public List<PurchaseOrderItem> getItems(
            @PathVariable Long purchaseOrderId) {

        return purchaseOrderItemService.getItems(purchaseOrderId);
    }

    // Update a purchase order item
@PutMapping("/{itemId}")
public PurchaseOrderItem updateItem(
        @PathVariable Long purchaseOrderId,
        @PathVariable Long itemId,
        @RequestBody PurchaseOrderItem item) {

    return purchaseOrderItemService.updateItem(
            purchaseOrderId, itemId, item);
}
}
