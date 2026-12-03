
package com.portfolio.inventory_management.service;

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

import com.portfolio.inventory_management.entity.Product;
import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.entity.StockTransaction;
import com.portfolio.inventory_management.repository.ProductRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderItemRepository;
import com.portfolio.inventory_management.repository.PurchaseOrderRepository;
import com.portfolio.inventory_management.repository.StockTransactionRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PurchaseReceivingServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private PurchaseOrderItemRepository purchaseOrderItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockTransactionRepository stockTransactionRepository;

    @InjectMocks
    private PurchaseReceivingService purchaseReceivingService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Helper method to create a sample ordered purchase order.
    private PurchaseOrder createSamplePurchaseOrder() {
        PurchaseOrder order = new PurchaseOrder();
        order.setPurchaseOrderId(1L);
        order.setStatus("ORDERED");
        return order;
    }

    // Helper method to create a sample product.
    private Product createSampleProduct() {
        Product product = new Product();
        product.setProductId(10L);
        product.setProductName("Test Keyboard");
        product.setStockQuantity(20);
        return product;
    }

    // Helper method to create a purchase order item.
    private PurchaseOrderItem createSampleItem(
            PurchaseOrder order, int quantityReceived) {

        PurchaseOrderItem item = new PurchaseOrderItem();
        item.setPurchaseOrderItemId(100L);
        item.setPurchaseOrder(order);
        item.setProductId(10L);
        item.setQuantityOrdered(10);
        item.setQuantityReceived(quantityReceived);
        return item;
    }

    /*
     * TEST 1: Successfully Receive Stock
     * Verifies that receiving stock increases product quantity,
     * updates the received quantity, records a transaction,
     * and updates the order status.
     */
    @Test
    void testReceiveItemSuccessfully() {
        PurchaseOrder order = createSamplePurchaseOrder();
        PurchaseOrderItem item = createSampleItem(order, 0);
        Product product = createSampleProduct();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));
        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        // The item is not fully received yet.
        when(purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(1L))
                .thenReturn(List.of(item));

        PurchaseOrderItem result =
                purchaseReceivingService.receiveItem(1L, 100L, 4);

        assertEquals(24, product.getStockQuantity());
        assertEquals(4, result.getQuantityReceived());
        assertEquals("PARTIALLY_RECEIVED", order.getStatus());

        verify(productRepository).save(product);
        verify(purchaseOrderItemRepository).save(item);
        verify(stockTransactionRepository).save(any(StockTransaction.class));
        verify(purchaseOrderRepository).save(order);
    }

    /*
     * TEST 2: Fully Receive Purchase Order Item
     * Verifies that the order status becomes RECEIVED when
     * all ordered quantities have been received.
     */
    @Test
    void testReceiveItemFully() {
        PurchaseOrder order = createSamplePurchaseOrder();
        PurchaseOrderItem item = createSampleItem(order, 6);
        Product product = createSampleProduct();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));
        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));
        when(purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(1L))
                .thenReturn(List.of(item));

        PurchaseOrderItem result =
                purchaseReceivingService.receiveItem(1L, 100L, 4);

        assertEquals(10, result.getQuantityReceived());
        assertEquals(24, product.getStockQuantity());
        assertEquals("RECEIVED", order.getStatus());

        verify(purchaseOrderRepository).save(order);
    }

    /*
     * TEST 3: Continue Receiving a Partially Received Order
     * Verifies that an order with PARTIALLY_RECEIVED status
     * can receive additional stock.
     */
    @Test
    void testReceiveItemForPartiallyReceivedOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setStatus("PARTIALLY_RECEIVED");

        PurchaseOrderItem item = createSampleItem(order, 3);
        Product product = createSampleProduct();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));
        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));
        when(purchaseOrderItemRepository
                .findByPurchaseOrder_PurchaseOrderId(1L))
                .thenReturn(List.of(item));

        PurchaseOrderItem result =
                purchaseReceivingService.receiveItem(1L, 100L, 2);

        assertEquals(5, result.getQuantityReceived());
        assertEquals(22, product.getStockQuantity());
        assertEquals("PARTIALLY_RECEIVED", order.getStatus());
    }

    /*
     * TEST 4: Reject Null Received Quantity
     * Verifies that a null quantity returns HTTP 400.
     */
    @Test
    void testReceiveItemWithNullQuantity() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).findById(anyLong());
    }

    /*
     * TEST 5: Reject Zero Received Quantity
     */
    @Test
    void testReceiveItemWithZeroQuantity() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 0)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).findById(anyLong());
    }

    /*
     * TEST 6: Reject Negative Received Quantity
     */
    @Test
    void testReceiveItemWithNegativeQuantity() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, -2)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderRepository, never()).findById(anyLong());
    }

    /*
     * TEST 7: Reject Nonexistent Purchase Order
     */
    @Test
    void testReceiveItemWithNonexistentPurchaseOrder() {
        when(purchaseOrderRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(99L, 100L, 2)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(purchaseOrderItemRepository, never()).findById(anyLong());
    }

    /*
     * TEST 8: Reject Purchase Order with Invalid Status
     * Only ORDERED and PARTIALLY_RECEIVED orders can receive stock.
     */
    @Test
    void testReceiveItemForDraftOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();
        order.setStatus("DRAFT");

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 2)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(purchaseOrderItemRepository, never()).findById(anyLong());
    }

    /*
     * TEST 9: Reject Nonexistent Purchase Order Item
     */
    @Test
    void testReceiveItemWithNonexistentItem() {
        PurchaseOrder order = createSamplePurchaseOrder();

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 2)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productRepository, never()).findById(anyLong());
    }

    /*
     * TEST 10: Reject Item Belonging to Another Purchase Order
     */
    @Test
    void testReceiveItemBelongingToAnotherOrder() {
        PurchaseOrder order = createSamplePurchaseOrder();

        PurchaseOrder anotherOrder = new PurchaseOrder();
        anotherOrder.setPurchaseOrderId(2L);
        anotherOrder.setStatus("ORDERED");

        PurchaseOrderItem item = createSampleItem(anotherOrder, 0);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 2)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(productRepository, never()).findById(anyLong());
    }

    /*
     * TEST 11: Reject Quantity Greater Than Remaining Ordered Quantity
     * Verifies that the received quantity cannot exceed the ordered amount.
     */
    @Test
    void testReceiveItemWithExcessQuantity() {
        PurchaseOrder order = createSamplePurchaseOrder();
        PurchaseOrderItem item = createSampleItem(order, 8);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 3)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(productRepository, never()).findById(anyLong());
        verify(stockTransactionRepository, never())
                .save(any(StockTransaction.class));
    }

    /*
     * TEST 12: Reject Nonexistent Product
     */
    @Test
    void testReceiveItemWithNonexistentProduct() {
        PurchaseOrder order = createSamplePurchaseOrder();
        PurchaseOrderItem item = createSampleItem(order, 0);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(purchaseOrderItemRepository.findById(100L))
                .thenReturn(Optional.of(item));
        when(productRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> purchaseReceivingService.receiveItem(1L, 100L, 2)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(stockTransactionRepository, never())
                .save(any(StockTransaction.class));
    }
}
