
package com.portfolio.inventory_management.controller;

import com.portfolio.inventory_management.entity.Supplier;
import com.portfolio.inventory_management.service.SupplierService;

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

@WebMvcTest(SupplierController.class)
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupplierService supplierService;

    // Creates a sample supplier for use in the tests.
    private Supplier createSupplier() {
        Supplier supplier = new Supplier();

        supplier.setSupplierId(1L);
        supplier.setSupplierName("ABC Electronics");
        supplier.setEmail("abc@example.com");
        supplier.setPhone("9876543210");
        supplier.setAddress("Dallas, Texas");

        return supplier;
    }

    // 1. Test POST /api/suppliers
    // A supplier should be created with HTTP 201.
    @Test
    void addSupplier_shouldReturnCreated() throws Exception {

        Supplier supplier = createSupplier();

        when(supplierService.addSupplier(any(Supplier.class)))
                .thenReturn(supplier);

        mockMvc.perform(post("/api/suppliers")
                .contentType("application/json")
                .content("""
                    {
                        "supplierName": "ABC Electronics",
                        "contactPerson": "John",
                        "email": "abc@example.com",
                        "phone": "9876543210",
                        "address": "Dallas, Texas"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.supplierId").value(1))
                .andExpect(jsonPath("$.supplierName").value("ABC Electronics"))
                .andExpect(jsonPath("$.email").value("abc@example.com"));

        verify(supplierService, times(1))
                .addSupplier(any(Supplier.class));
    }

    // 2. Test GET /api/suppliers
    // Should return all suppliers.
    @Test
    void getAllSuppliers_shouldReturnSupplierList() throws Exception {

        Supplier supplier = createSupplier();

        when(supplierService.getAllSuppliers())
                .thenReturn(List.of(supplier));

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].supplierId").value(1))
                .andExpect(jsonPath("$[0].supplierName").value("ABC Electronics"));

        verify(supplierService, times(1)).getAllSuppliers();
    }

    // 3. Test GET /api/suppliers/{id}
    // Should return the supplier matching the requested ID.
    @Test
    void getSupplierById_shouldReturnSupplier() throws Exception {

        Supplier supplier = createSupplier();

        when(supplierService.getSupplierById(1L))
                .thenReturn(supplier);

        mockMvc.perform(get("/api/suppliers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierId").value(1))
                .andExpect(jsonPath("$.supplierName").value("ABC Electronics"));

        verify(supplierService, times(1)).getSupplierById(1L);
    }

    // 4. Test PUT /api/suppliers/{id}
    // Should return the updated supplier.
    @Test
    void updateSupplier_shouldReturnUpdatedSupplier() throws Exception {

        Supplier supplier = createSupplier();
        supplier.setSupplierName("ABC Technologies");

        when(supplierService.updateSupplier(eq(1L), any(Supplier.class)))
                .thenReturn(supplier);

        mockMvc.perform(put("/api/suppliers/1")
                .contentType("application/json")
                .content("""
                    {
                        "supplierName": "ABC Technologies",
                        "contactPerson": "John",
                        "email": "abc@example.com",
                        "phone": "9876543210",
                        "address": "Dallas, Texas"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierName").value("ABC Technologies"));

        verify(supplierService, times(1))
                .updateSupplier(eq(1L), any(Supplier.class));
    }

    // 5. Test DELETE /api/suppliers/{id}
    // Successful deletion should return HTTP 204.
    @Test
    void deleteSupplier_shouldReturnNoContent() throws Exception {

        doNothing().when(supplierService).deleteSupplier(1L);

        mockMvc.perform(delete("/api/suppliers/1"))
                .andExpect(status().isNoContent());

        verify(supplierService, times(1)).deleteSupplier(1L);
    }
}
