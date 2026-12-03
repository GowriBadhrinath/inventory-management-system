
package com.portfolio.inventory_management.controller;

import com.portfolio.inventory_management.entity.PurchaseOrderItem;
import com.portfolio.inventory_management.service.PurchaseReceivingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PurchaseReceivingController.class)
class PurchaseReceivingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PurchaseReceivingService purchaseReceivingService;

    // 1. Test POST /api/purchase-orders/{purchaseOrderId}/items/{itemId}/receive
    // A valid receiving request should return HTTP 200.
    @Test
    void receiveItem_shouldReturnReceivedPurchaseOrderItem() throws Exception {

        PurchaseOrderItem purchaseOrderItem = new PurchaseOrderItem();
        purchaseOrderItem.setPurchaseOrderItemId(1L);
        purchaseOrderItem.setQuantityReceived(5);

        when(purchaseReceivingService.receiveItem(1L, 1L, 5))
                .thenReturn(purchaseOrderItem);

        mockMvc.perform(post("/api/purchase-orders/1/items/1/receive")
                .contentType("application/json")
                .content("""
                    {
                        "receivedQuantity": 5
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchaseOrderItemId").value(1))
                .andExpect(jsonPath("$.quantityReceived").value(5));

        verify(purchaseReceivingService, times(1))
                .receiveItem(1L, 1L, 5);
    }

    // 2. Test receiving with a missing quantity.
    // The controller currently has no @Valid validation,
    // so null is passed to the service.
    @Test
    void receiveItem_withMissingQuantity_shouldPassNullToService() throws Exception {

        PurchaseOrderItem purchaseOrderItem = new PurchaseOrderItem();
        purchaseOrderItem.setPurchaseOrderItemId(1L);

        when(purchaseReceivingService.receiveItem(1L, 1L, null))
                .thenReturn(purchaseOrderItem);

        mockMvc.perform(post("/api/purchase-orders/1/items/1/receive")
                .contentType("application/json")
                .content("{}"))
                .andExpect(status().isOk());

        verify(purchaseReceivingService, times(1))
                .receiveItem(1L, 1L, null);
    }
}
