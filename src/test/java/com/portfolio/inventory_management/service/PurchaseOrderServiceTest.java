
package com.portfolio.inventory_management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.repository.PurchaseOrderItemRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderRepository;
import com.portfolio.inventory_management.repository.SupplierRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private PurchaseOrderItemRepository purchaseOrderItemRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private PurchaseOrderService purchaseOrderService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Helper method to create a sample purchase order.
    private PurchaseOrder createSamplePurchaseOrder() {
        PurchaseOrder order = new PurchaseOrder();
        order.setPurchaseOrderId(1L);
        order.setSupplierId(1L);
        order.setOrderDate(LocalDate.of(2026, 1, 10));
        order.setExpectedDeliveryDate(LocalDate.of(2026, 1, 20));
        order.setStatus("DRAFT");
        order.setNotes("Test purchase order");
        return order;
    }

    /*
     * TEST 1: Successfully Add Purchase Order
     * Verifies that a valid purchase order is saved with DRAFT status.
     */
    @Test
    void testAddPurchaseOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(supplierRepository.existsById(1L)).thenReturn(true);
        when(purchaseOrderRepository.save(order)).thenReturn(order);

        PurchaseOrder result = purchaseOrderService.addPurchaseOrder(order);

        assertNotNull(result);
        assertEquals("DRAFT", result.getStatus());
        assertEquals(1L, result.getSupplierId());

        verify(supplierRepository).existsById(1L);
        verify(purchaseOrderRepository).save(order);
    }

    /*
     * TEST 2: Add Purchase Order Without Supplier
     * Verifies that a purchase order with a null supplier ID returns 404.
     */
    @Test
    void testAddPurchaseOrderWithoutSupplier() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setSupplierId(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.addPurchaseOrder(order)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    /*
     * TEST 3: Add Purchase Order with Nonexistent Supplier
     * Verifies that the service rejects an unknown supplier.
     */
    @Test
    void testAddPurchaseOrderWithNonexistentSupplier() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(supplierRepository.existsById(1L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.addPurchaseOrder(order)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    /*
     * TEST 4: Automatically Set Order Date
     * Verifies that today's date is assigned when orderDate is null.
     */
    @Test
    void testAddPurchaseOrderWithNullOrderDate() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setOrderDate(null);

        when(supplierRepository.existsById(1L)).thenReturn(true);
        when(purchaseOrderRepository.save(order)).thenReturn(order);

        PurchaseOrder result = purchaseOrderService.addPurchaseOrder(order);

        assertEquals(LocalDate.now(), result.getOrderDate());
        assertEquals("DRAFT", result.getStatus());

        verify(purchaseOrderRepository).save(order);
    }

    /*
     * TEST 5: Successfully Retrieve All Purchase Orders
     */
    @Test
    void testGetAllPurchaseOrders() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(purchaseOrderRepository.findAll())
                .thenReturn(List.of(order));

        List<PurchaseOrder> result =
                purchaseOrderService.getAllPurchaseOrders();

        assertEquals(1, result.size());
        assertEquals("DRAFT", result.get(0).getStatus());

        verify(purchaseOrderRepository).findAll();
    }

    /*
     * TEST 6: Successfully Retrieve Purchase Order by ID
     */
    @Test
    void testGetPurchaseOrderById() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        PurchaseOrder result = purchaseOrderService.getPurchaseOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getPurchaseOrderId());

        verify(purchaseOrderRepository).findById(1L);
    }

    /*
     * TEST 7: Retrieve Nonexistent Purchase Order
     * Verifies that a missing purchase order returns 404 Not Found.
     */
    @Test
    void testGetPurchaseOrderByIdNotFound() {
        when(purchaseOrderRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.getPurchaseOrderById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    /*
     * TEST 8: Successfully Update Draft Purchase Order
     */
    @Test
    void testUpdatePurchaseOrder() {
        PurchaseOrder existingOrder = createSamplePurchaseOrder();

        PurchaseOrder updatedOrder = createSamplePurchaseOrder();
        updatedOrder.setSupplierId(2L);
        updatedOrder.setOrderDate(LocalDate.of(2026, 2, 1));
        updatedOrder.setExpectedDeliveryDate(LocalDate.of(2026, 2, 15));
        updatedOrder.setNotes("Updated purchase order");

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(existingOrder));
        when(supplierRepository.existsById(2L)).thenReturn(true);
        when(purchaseOrderRepository.save(existingOrder))
                .thenReturn(existingOrder);

        PurchaseOrder result =
                purchaseOrderService.updatePurchaseOrder(1L, updatedOrder);

        assertEquals(2L, result.getSupplierId());
        assertEquals(LocalDate.of(2026, 2, 1), result.getOrderDate());
        assertEquals(LocalDate.of(2026, 2, 15),
                result.getExpectedDeliveryDate());
        assertEquals("Updated purchase order", result.getNotes());

        verify(purchaseOrderRepository).save(existingOrder);
    }

    /*
     * TEST 9: Update Non-Draft Purchase Order
     * Verifies that only DRAFT purchase orders can be updated.
     */
    @Test
    void testUpdateNonDraftPurchaseOrder() {
        PurchaseOrder existingOrder = createSamplePurchaseOrder();
        existingOrder.setStatus("ORDERED");

        PurchaseOrder updatedOrder = createSamplePurchaseOrder();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(existingOrder));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.updatePurchaseOrder(1L, updatedOrder)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
        verify(supplierRepository, never()).existsById(anyLong());
    }

    /*
     * TEST 10: Update Purchase Order with Nonexistent Supplier
     */
    @Test
    void testUpdatePurchaseOrderWithNonexistentSupplier() {
        PurchaseOrder existingOrder = createSamplePurchaseOrder();
        PurchaseOrder updatedOrder = createSamplePurchaseOrder();
        updatedOrder.setSupplierId(99L);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(existingOrder));
        when(supplierRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.updatePurchaseOrder(1L, updatedOrder)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    /*
     * TEST 11: Successfully Place Purchase Order
     * Verifies that a draft order containing items changes to ORDERED.
     */
    @Test
    void testPlacePurchaseOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setItems(List.of(new PurchaseOrderItem()));

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderRepository.save(order)).thenReturn(order);

        PurchaseOrder result = purchaseOrderService.placePurchaseOrder(1L);

        assertEquals("ORDERED", result.getStatus());

        verify(purchaseOrderRepository).save(order);
    }

    /*
     * TEST 12: Place Purchase Order Without Items
     * Verifies that an empty purchase order cannot be placed.
     */
    @Test
    void testPlacePurchaseOrderWithoutItems() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setItems(List.of());

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.placePurchaseOrder(1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    /*
     * TEST 13: Place Purchase Order with Null Items
     * Verifies that a null item list also prevents placing the order.
     */
    @Test
    void testPlacePurchaseOrderWithNullItems() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setItems(null);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.placePurchaseOrder(1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    /*
     * TEST 14: Place an Already Placed Purchase Order
     * Verifies that only DRAFT orders can be placed.
     */
    @Test
    void testPlaceAlreadyPlacedPurchaseOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setStatus("ORDERED");
        order.setItems(List.of(new PurchaseOrderItem()));

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.placePurchaseOrder(1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    /*
     * TEST 15: Successfully Delete Purchase Order Without Items
     * Verifies that an order with no items can be deleted.
     */
    @Test
    void testDeletePurchaseOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(1L))
                .thenReturn(List.of());

        assertDoesNotThrow(() -> purchaseOrderService.deletePurchaseOrder(1L));

        verify(purchaseOrderRepository).delete(order);
    }

    /*
     * TEST 16: Delete Purchase Order Containing Items
     * Verifies that an order with items cannot be deleted.
     */
    @Test
    void testDeletePurchaseOrderWithItems() {
        PurchaseOrder order = createSamplePurchaseOrder();
        PurchaseOrderItem item = new PurchaseOrderItem();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(1L))
                .thenReturn(List.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.deletePurchaseOrder(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).delete(any(PurchaseOrder.class));
    }

    /*
     * TEST 17: Delete Nonexistent Purchase Order
     * Verifies that deleting a missing order returns 404 Not Found.
     */
    @Test
    void testDeletePurchaseOrderNotFound() {
        when(purchaseOrderRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseOrderService.deletePurchaseOrder(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(purchaseOrderItemRepository, never())
                .findByPurchaseOrder_PurchaseOrderId(anyLong());
        verify(purchaseOrderRepository, never()).delete(any(PurchaseOrder.class));
    }
}
