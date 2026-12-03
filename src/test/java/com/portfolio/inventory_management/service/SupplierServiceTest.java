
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

import com.portfolio.inventory_management.entity.Supplier;
import com.portfolio.inventory_management.repository.SupplierRepository;
import com.portfolio.inventory_management.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private SupplierService supplierService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    // Helper method to create a sample supplier.
    private Supplier createSampleSupplier() {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(1L);
        supplier.setSupplierName("ABC Electronics");
        supplier.setEmail("abc@example.com");
        supplier.setPhone("9876543210");
        supplier.setAddress("123 Main Street");
        return supplier;
    }

    /*
     * TEST 1: Successfully Add Supplier
     * Verifies that a supplier with a unique email is saved.
     */
    @Test
    void testAddSupplier() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.existsByEmail("abc@example.com"))
                .thenReturn(false);
        when(supplierRepository.save(supplier)).thenReturn(supplier);

        Supplier result = supplierService.addSupplier(supplier);

        assertNotNull(result);
        assertEquals("ABC Electronics", result.getSupplierName());
        assertEquals("abc@example.com", result.getEmail());

        verify(supplierRepository).existsByEmail("abc@example.com");
        verify(supplierRepository).save(supplier);
    }

    /*
     * TEST 2: Add Supplier with Duplicate Email
     * Verifies that a duplicate email returns HTTP 409 Conflict.
     */
    @Test
    void testAddSupplierWithDuplicateEmail() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.existsByEmail("abc@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> supplierService.addSupplier(supplier)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(supplierRepository, never()).save(any(Supplier.class));
    }

    /*
     * TEST 3: Add Supplier Without Email
     * Verifies that a supplier with a null email can be saved.
     */
    @Test
    void testAddSupplierWithoutEmail() {
        Supplier supplier = createSampleSupplier();
        supplier.setEmail(null);

        when(supplierRepository.save(supplier)).thenReturn(supplier);

        Supplier result = supplierService.addSupplier(supplier);

        assertNotNull(result);
        assertNull(result.getEmail());

        verify(supplierRepository, never()).existsByEmail(anyString());
        verify(supplierRepository).save(supplier);
    }

    /*
     * TEST 4: Successfully Retrieve All Suppliers
     * Verifies that all suppliers are returned from the repository.
     */
    @Test
    void testGetAllSuppliers() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.findAll())
                .thenReturn(List.of(supplier));

        List<Supplier> result = supplierService.getAllSuppliers();

        assertEquals(1, result.size());
        assertEquals("ABC Electronics", result.get(0).getSupplierName());

        verify(supplierRepository).findAll();
    }

    /*
     * TEST 5: Successfully Retrieve Supplier by ID
     * Verifies that an existing supplier is returned.
     */
    @Test
    void testGetSupplierById() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        Supplier result = supplierService.getSupplierById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getSupplierId());
        assertEquals("ABC Electronics", result.getSupplierName());

        verify(supplierRepository).findById(1L);
    }

    /*
     * TEST 6: Retrieve Nonexistent Supplier
     * Verifies that a missing supplier returns HTTP 404 Not Found.
     */
    @Test
    void testGetSupplierByIdNotFound() {
        when(supplierRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> supplierService.getSupplierById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    /*
     * TEST 7: Successfully Update Supplier
     * Verifies that supplier information is updated.
     */
    @Test
    void testUpdateSupplier() {
        Supplier existingSupplier = createSampleSupplier();

        Supplier updatedSupplier = createSampleSupplier();
        updatedSupplier.setSupplierName("XYZ Technologies");
        updatedSupplier.setEmail("xyz@example.com");
        updatedSupplier.setPhone("9123456780");
        updatedSupplier.setAddress("456 Park Avenue");

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(existingSupplier));
        when(supplierRepository.existsByEmail("xyz@example.com"))
                .thenReturn(false);
        when(supplierRepository.save(existingSupplier))
                .thenReturn(existingSupplier);

        Supplier result = supplierService.updateSupplier(1L, updatedSupplier);

        assertEquals("XYZ Technologies", result.getSupplierName());
        assertEquals("xyz@example.com", result.getEmail());
        assertEquals("9123456780", result.getPhone());
        assertEquals("456 Park Avenue", result.getAddress());

        verify(supplierRepository).save(existingSupplier);
    }

    /*
     * TEST 8: Update Supplier with Duplicate Email
     * Verifies that changing to another supplier's email returns 409 Conflict.
     */
    @Test
    void testUpdateSupplierWithDuplicateEmail() {
        Supplier existingSupplier = createSampleSupplier();

        Supplier updatedSupplier = createSampleSupplier();
        updatedSupplier.setEmail("other@example.com");

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(existingSupplier));
        when(supplierRepository.existsByEmail("other@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> supplierService.updateSupplier(1L, updatedSupplier)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(supplierRepository, never()).save(any(Supplier.class));
    }

    /*
     * TEST 9: Update Supplier Without Changing Email
     * Verifies that the existing email can be retained without a duplicate check.
     */
    @Test
    void testUpdateSupplierWithoutChangingEmail() {
        Supplier existingSupplier = createSampleSupplier();

        Supplier updatedSupplier = createSampleSupplier();
        updatedSupplier.setSupplierName("ABC Electronics Updated");

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(existingSupplier));
        when(supplierRepository.save(existingSupplier))
                .thenReturn(existingSupplier);

        Supplier result = supplierService.updateSupplier(1L, updatedSupplier);

        assertEquals("ABC Electronics Updated", result.getSupplierName());
        assertEquals("abc@example.com", result.getEmail());

        verify(supplierRepository, never()).existsByEmail(anyString());
        verify(supplierRepository).save(existingSupplier);
    }

    /*
     * TEST 10: Successfully Delete Supplier
     * Verifies that a supplier with no assigned products can be deleted.
     */
    @Test
    void testDeleteSupplier() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));
        when(productRepository.countBySupplierId(1L))
                .thenReturn(0L);

        assertDoesNotThrow(() -> supplierService.deleteSupplier(1L));

        verify(supplierRepository).delete(supplier);
    }

    /*
     * TEST 11: Delete Supplier with Assigned Products
     * Verifies that a supplier with assigned products cannot be deleted.
     */
    @Test
    void testDeleteSupplierWithAssignedProducts() {
        Supplier supplier = createSampleSupplier();

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));
        when(productRepository.countBySupplierId(1L))
                .thenReturn(2L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> supplierService.deleteSupplier(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(supplierRepository, never()).delete(any(Supplier.class));
    }

    /*
     * TEST 12: Delete Nonexistent Supplier
     * Verifies that attempting to delete a missing supplier returns 404.
     */
    @Test
    void testDeleteSupplierNotFound() {
        when(supplierRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> supplierService.deleteSupplier(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productRepository, never()).countBySupplierId(anyLong());
        verify(supplierRepository, never()).delete(any(Supplier.class));
    }
}
