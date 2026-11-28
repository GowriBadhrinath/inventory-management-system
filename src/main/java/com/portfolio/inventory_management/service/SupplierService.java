
package com.portfolio.inventory_management.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.portfolio.inventory_management.entity.Supplier;
import com.portfolio.inventory_management.repository.SupplierRepository;
import com.portfolio.inventory_management.repository.ProductRepository;

/*
Add a supplier.
Retrieve all suppliers.
Retrieve a supplier by ID.
Update supplier information.
Delete a supplier safely.

business rules:
- Prevent duplicate supplier email addresses.
- Prevent deleting suppliers that are assigned to products.
*/
@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(
            SupplierRepository supplierRepository,
            ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    // Create supplier
    public Supplier addSupplier(Supplier supplier) {

        if (supplier.getEmail() != null
                && !supplier.getEmail().isBlank()
                && supplierRepository.existsByEmail(supplier.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supplier email already exists"
            );
        }

        return supplierRepository.save(supplier);
    }

    // Get all suppliers
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    // Get supplier by ID
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Supplier not found with ID: " + id
                ));
    }

    // Update supplier
    public Supplier updateSupplier(Long id, Supplier updatedSupplier) {

        Supplier existingSupplier = getSupplierById(id);

        String newEmail = updatedSupplier.getEmail();

        if (newEmail != null && !newEmail.isBlank()
                && !newEmail.equalsIgnoreCase(existingSupplier.getEmail())
                && supplierRepository.existsByEmail(newEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supplier email already exists"
            );
        }

        existingSupplier.setSupplierName(updatedSupplier.getSupplierName());
        existingSupplier.setEmail(newEmail);
        existingSupplier.setPhone(updatedSupplier.getPhone());
        existingSupplier.setAddress(updatedSupplier.getAddress());

        return supplierRepository.save(existingSupplier);
    }

    // Delete supplier
    public void deleteSupplier(Long id) {

        Supplier existingSupplier = getSupplierById(id);

        long productCount = productRepository.countBySupplierId(id);

        if (productCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete supplier because products are assigned to it"
            );
        }

        supplierRepository.delete(existingSupplier);
    }
}
