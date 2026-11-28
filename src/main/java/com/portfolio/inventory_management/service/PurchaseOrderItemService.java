
package com.portfolio.inventory_management.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.repository.PurchaseOrderItemRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderRepository;
import com.portfolio.inventory_management.repository.ProductRepository;

@Service
public class PurchaseOrderItemService {

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderItemService(
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            ProductRepository productRepository) {

        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.productRepository = productRepository;
    }

    // Add an item to an existing purchase order
    public PurchaseOrderItem addItem(
            Long purchaseOrderId,
            PurchaseOrderItem item) {

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase order not found"));

        // Only allow items to be added to draft orders
        if (!"DRAFT".equals(purchaseOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Items can only be added to draft purchase orders");
        }

        // Check whether the product exists
        if (item.getProductId() == null ||
                !productRepository.existsById(item.getProductId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found");
        }

        // Validate ordered quantity
        if (item.getQuantityOrdered() == null ||
                item.getQuantityOrdered() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity ordered must be greater than zero");
        }

        // Validate unit cost
        if (item.getUnitCost() == null ||
                item.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unit cost cannot be negative");
        }

        // Check for duplicate product in this purchase order
        List<PurchaseOrderItem> existingItems =
                purchaseOrderItemRepository
                        .findByPurchaseOrder_PurchaseOrderId(
                                purchaseOrderId);

        boolean productAlreadyAdded = existingItems.stream()
                .anyMatch(existing ->
                        existing.getProductId().equals(item.getProductId()));

        if (productAlreadyAdded) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This product is already added to the purchase order");
        }

        // Set the relationship between item and purchase order
        item.setPurchaseOrder(purchaseOrder);

        // Add item to the purchase order's item collection
        purchaseOrder.getItems().add(item);

        // Initialize received quantity
        item.setQuantityReceived(0);

        // Save the item
        return purchaseOrderItemRepository.save(item);
    }

    // Get all items belonging to a purchase order
public List<PurchaseOrderItem> getItems(Long purchaseOrderId) {

        if (!purchaseOrderRepository.existsById(purchaseOrderId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Purchase order not found");
        }

        return purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(purchaseOrderId);
}

// Update an existing purchase order item
public PurchaseOrderItem updateItem(
        Long purchaseOrderId,
        Long itemId,
        PurchaseOrderItem updatedItem) {

    // Find the purchase order
    PurchaseOrder purchaseOrder = purchaseOrderRepository
            .findById(purchaseOrderId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Purchase order not found"));

    // Only allow updates when the order is DRAFT
    if (!"DRAFT".equals(purchaseOrder.getStatus())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only DRAFT purchase orders can be updated");
    }

    // Find the existing item
    PurchaseOrderItem existingItem = purchaseOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Purchase order item not found"));

    // Make sure this item belongs to this purchase order
    if (!existingItem.getPurchaseOrder().getPurchaseOrderId()
            .equals(purchaseOrderId)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Purchase order item not found in this purchase order");
    }

    // Validate quantity
    if (updatedItem.getQuantityOrdered() == null ||
            updatedItem.getQuantityOrdered() <= 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Quantity ordered must be greater than zero");
    }

    // Do not allow quantity below already received quantity
    if (updatedItem.getQuantityOrdered()
            < existingItem.getQuantityReceived()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Ordered quantity cannot be less than quantity already received");
    }

    // Validate unit cost
    if (updatedItem.getUnitCost() == null ||
            updatedItem.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unit cost cannot be negative");
    }

    // Update only the editable fields
    existingItem.setQuantityOrdered(updatedItem.getQuantityOrdered());
    existingItem.setUnitCost(updatedItem.getUnitCost());

    return purchaseOrderItemRepository.save(existingItem);
}
}
