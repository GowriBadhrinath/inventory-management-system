
package com.portfolio.inventory_management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.transaction.annotation.Transactional;

import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.repository.PurchaseOrderItemRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderRepository;
import com.portfolio.inventory_management.repository.SupplierRepository;

/*
This service will allow us to:
- Create a purchase order.
- Retrieve all purchase orders.
- Retrieve a purchase order by ID.
- Update a purchase order.
- Delete a purchase order if it has no items.
Business rule:
-New purchase orders always start with DRAFT status.
-The supplier must already exist.
-Only draft orders can be updated.
-An order containing items cannot be deleted. This protects the purchasing records.

*/

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            SupplierRepository supplierRepository) {

        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.supplierRepository = supplierRepository;
    }

   
   // Create a purchase order with its items
@Transactional
public PurchaseOrder addPurchaseOrder(PurchaseOrder purchaseOrder) {

    if (purchaseOrder.getSupplierId() == null ||
            !supplierRepository.existsById(purchaseOrder.getSupplierId())) {

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Supplier not found");
    }

    if (purchaseOrder.getOrderDate() == null) {
        purchaseOrder.setOrderDate(LocalDate.now());
    }

    purchaseOrder.setStatus("DRAFT");

    // Connect every item to this purchase order
    if (purchaseOrder.getItems() != null) {

        for (PurchaseOrderItem item : purchaseOrder.getItems()) {

            item.setPurchaseOrder(purchaseOrder);

            if (item.getQuantityReceived() == null) {
                item.setQuantityReceived(0);
            }
        }
    }

    return purchaseOrderRepository.save(purchaseOrder);
}

    // Get all purchase orders
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll();
    }

    // Get purchase order by ID
    public PurchaseOrder getPurchaseOrderById(Long id) {

        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase order not found"));
    }

    // Update a purchase order
    public PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrder updatedOrder) {

        PurchaseOrder existingOrder = getPurchaseOrderById(id);

        if (!"DRAFT".equals(existingOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only draft purchase orders can be updated");
        }

        if (updatedOrder.getSupplierId() == null ||
                !supplierRepository.existsById(updatedOrder.getSupplierId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Supplier not found");
        }

        existingOrder.setSupplierId(updatedOrder.getSupplierId());
        existingOrder.setOrderDate(updatedOrder.getOrderDate());
        existingOrder.setExpectedDeliveryDate(
                updatedOrder.getExpectedDeliveryDate());
        existingOrder.setNotes(updatedOrder.getNotes());

        return purchaseOrderRepository.save(existingOrder);
    }



    //Stock transacrion
    // Place a purchase order with the supplier
    public PurchaseOrder placePurchaseOrder(Long id) {

        PurchaseOrder existingOrder = getPurchaseOrderById(id);

        if (!"DRAFT".equals(existingOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only draft purchase orders can be placed");
        }

        if (existingOrder.getItems() == null ||
                existingOrder.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot place a purchase order without items");
        }

        existingOrder.setStatus("ORDERED");

        return purchaseOrderRepository.save(existingOrder);
    }




    // Delete a purchase order
    public void deletePurchaseOrder(Long id) {

        PurchaseOrder existingOrder = getPurchaseOrderById(id);

        if (!purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a purchase order that contains items");
        }

        purchaseOrderRepository.delete(existingOrder);
    }
}
