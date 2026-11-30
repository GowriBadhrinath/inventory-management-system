
package com.portfolio.inventory_management.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.entity.StockTransaction;
import com.portfolio.inventory_management.repository.ProductRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderItemRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderRepository;
import com.portfolio.inventory_management.repository.StockTransactionRepository;

/*
The service will:
- Accept a received quantity.
- Validate the purchase order is ORDERED or PARTIALLY_RECEIVED.
- Prevent zero, negative, or excess quantities.
- Increase product stock.
- Update quantityReceived.
- Record an IN stock transaction.
- Set the order to PARTIALLY_RECEIVED or RECEIVED.
*/

@Service
public class PurchaseReceivingService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final ProductRepository productRepository;
    private final StockTransactionRepository stockTransactionRepository;

    public PurchaseReceivingService(
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            ProductRepository productRepository,
            StockTransactionRepository stockTransactionRepository) {

        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.productRepository = productRepository;
        this.stockTransactionRepository = stockTransactionRepository;
    }

    // Receive stock for one purchase order item
    @Transactional
    public PurchaseOrderItem receiveItem(
            Long purchaseOrderId,
            Long itemId,
            Integer receivedQuantity) {

        // Validate received quantity
        if (receivedQuantity == null || receivedQuantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Received quantity must be greater than zero");
        }

        // Find purchase order
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findById(purchaseOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Purchase order not found"));

        // Check order status
        if (!"ORDERED".equals(purchaseOrder.getStatus())
                && !"PARTIALLY_RECEIVED".equals(purchaseOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only ordered or partially received purchase orders can receive stock");
        }

        // Find purchase order item
        PurchaseOrderItem item = purchaseOrderItemRepository
                .findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Purchase order item not found"));

        // Make sure item belongs to this purchase order
        if (!item.getPurchaseOrder().getPurchaseOrderId()
                .equals(purchaseOrderId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Purchase order item does not belong to this purchase order");
        }

        // Prevent receiving more than ordered
        int newReceivedQuantity = item.getQuantityReceived()
                + receivedQuantity;

        if (newReceivedQuantity > item.getQuantityOrdered()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Received quantity cannot exceed ordered quantity");
        }

        // Find product
        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"));

        // Increase product stock
        product.setStockQuantity(
                product.getStockQuantity() + receivedQuantity);

        productRepository.save(product);

        // Update quantity received
        item.setQuantityReceived(newReceivedQuantity);

        purchaseOrderItemRepository.save(item);

        // Record stock transaction
        StockTransaction transaction = new StockTransaction();
        transaction.setProductId(product.getProductId());
        transaction.setTransactionType("IN");
        transaction.setQuantity(receivedQuantity);
        transaction.setRemarks(
                "Received against purchase order #" + purchaseOrderId);

        stockTransactionRepository.save(transaction);

        // Update purchase order status
        List<PurchaseOrderItem> items =
                purchaseOrderItemRepository
                        .findByPurchaseOrder_PurchaseOrderId(purchaseOrderId);

        boolean allReceived = items.stream().allMatch(
                orderItem -> orderItem.getQuantityReceived()
                        .equals(orderItem.getQuantityOrdered()));

        boolean anyReceived = items.stream().anyMatch(
                orderItem -> orderItem.getQuantityReceived() > 0);

        if (allReceived) {
            purchaseOrder.setStatus("RECEIVED");
        } else if (anyReceived) {
            purchaseOrder.setStatus("PARTIALLY_RECEIVED");
        }

        purchaseOrderRepository.save(purchaseOrder);

        return item;
    }
}
