
package com.portfolio.inventory_management.controller;

import com.portfolio.inventory_management.entity.PurchaseOrder;
import com.portfolio.inventory_management.service.PurchaseOrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PurchaseOrderController.class)
class PurchaseOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PurchaseOrderService purchaseOrderService;

    // Creates a sample purchase order for the tests.
    private PurchaseOrder createPurchaseOrder() {
        PurchaseOrder purchaseOrder = new PurchaseOrder();

        purchaseOrder.setPurchaseOrderId(1L);
        purchaseOrder.setStatus("DRAFT");

        return purchaseOrder;
    }

    // 1. Test POST /api/purchase-orders
    // A purchase order should be created with HTTP 201.
    @Test
    void addPurchaseOrder_shouldReturnCreated() throws Exception {

        PurchaseOrder purchaseOrder = createPurchaseOrder();

        when(purchaseOrderService.addPurchaseOrder(any(PurchaseOrder.class)))
                .thenReturn(purchaseOrder);

        mockMvc.perform(post("/api/purchase-orders")
                .contentType("application/json")
                .content("""
                    {
                        "status": "DRAFT"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.purchaseOrderId").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(purchaseOrderService, times(1))
                .addPurchaseOrder(any(PurchaseOrder.class));
    }

    // 2. Test GET /api/purchase-orders
    // Should return all purchase orders.
    @Test
    void getAllPurchaseOrders_shouldReturnList() throws Exception {

        PurchaseOrder purchaseOrder = createPurchaseOrder();

        when(purchaseOrderService.getAllPurchaseOrders())
                .thenReturn(List.of(purchaseOrder));

        mockMvc.perform(get("/api/purchase-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].purchaseOrderId").value(1))
                .andExpect(jsonPath("$[0].status").value("DRAFT"));

        verify(purchaseOrderService, times(1))
                .getAllPurchaseOrders();
    }

    // 3. Test GET /api/purchase-orders/{id}
    // Should return the purchase order matching the requested ID.
    @Test
    void getPurchaseOrderById_shouldReturnPurchaseOrder() throws Exception {

        PurchaseOrder purchaseOrder = createPurchaseOrder();

        when(purchaseOrderService.getPurchaseOrderById(1L))
                .thenReturn(purchaseOrder);

        mockMvc.perform(get("/api/purchase-orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseOrderId").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(purchaseOrderService, times(1))
                .getPurchaseOrderById(1L);
    }

    // 4. Test PUT /api/purchase-orders/{id}
    // Should return the updated purchase order.
    @Test
    void updatePurchaseOrder_shouldReturnUpdatedPurchaseOrder() throws Exception {

        PurchaseOrder purchaseOrder = createPurchaseOrder();

        when(purchaseOrderService.updatePurchaseOrder(
                eq(1L), any(PurchaseOrder.class)))
                .thenReturn(purchaseOrder);

        mockMvc.perform(put("/api/purchase-orders/1")
                .contentType("application/json")
                .content("""
                    {
                        "status": "DRAFT"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseOrderId").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(purchaseOrderService, times(1))
                .updatePurchaseOrder(eq(1L), any(PurchaseOrder.class));
    }

    // 5. Test DELETE /api/purchase-orders/{id}
    // Successful deletion should return HTTP 204.
    @Test
    void deletePurchaseOrder_shouldReturnNoContent() throws Exception {

        doNothing().when(purchaseOrderService).deletePurchaseOrder(1L);

        mockMvc.perform(delete("/api/purchase-orders/1"))
                .andExpect(status().isNoContent());

        verify(purchaseOrderService, times(1))
                .deletePurchaseOrder(1L);
    }

    // 6. Test PUT /api/purchase-orders/{id}/place
    // Placing a purchase order should return the updated order.
    @Test
    void placePurchaseOrder_shouldReturnPlacedPurchaseOrder() throws Exception {

        PurchaseOrder purchaseOrder = createPurchaseOrder();

        when(purchaseOrderService.placePurchaseOrder(1L))
                .thenReturn(purchaseOrder);

        mockMvc.perform(put("/api/purchase-orders/1/place"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseOrderId").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(purchaseOrderService, times(1))
                .placePurchaseOrder(1L);
    }
}
