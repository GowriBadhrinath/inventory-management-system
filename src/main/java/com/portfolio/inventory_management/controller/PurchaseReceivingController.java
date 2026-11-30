
package com.portfolio.inventory_management.controller;

import org.springframework.web.bind.annotation.*;

import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.service.PurchaseReceivingService;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseReceivingController {

    private final PurchaseReceivingService purchaseReceivingService;

    public PurchaseReceivingController(
            PurchaseReceivingService purchaseReceivingService) {
        this.purchaseReceivingService = purchaseReceivingService;
    }

    // Receive stock for a purchase order item
    @PostMapping("/{purchaseOrderId}/items/{itemId}/receive")
    public PurchaseOrderItem receiveItem(
            @PathVariable Long purchaseOrderId,
            @PathVariable Long itemId,
            @RequestBody ReceiveStockRequest request) {

        return purchaseReceivingService.receiveItem(
                purchaseOrderId,
                itemId,
                request.getReceivedQuantity());
    }

    // Request body for receiving stock
    public static class ReceiveStockRequest {

        private Integer receivedQuantity;

        public Integer getReceivedQuantity() {
            return receivedQuantity;
        }

        public void setReceivedQuantity(Integer receivedQuantity) {
            this.receivedQuantity = receivedQuantity;
        }
    }
}
