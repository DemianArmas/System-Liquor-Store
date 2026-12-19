package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.persistence.SupplierRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public final class SupplierService {
    private final StoreData data;
    private final SupplierRepository supplierRepository;
    private int lastAssignedId;

    public SupplierService(StoreData data) {
        this(data, null);
    }

    public SupplierService(StoreData data, SupplierRepository supplierRepository) {
        this.data = Objects.requireNonNull(data);
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> getSuppliers() {
        return new ArrayList<>(data.getSuppliers());
    }

    public Supplier findSupplier(int id) {
        for (Supplier supplier : data.getSuppliers()) {
            if (supplier.getSupplierId() == id) {
                return supplier;
            }
        }
        return null;
    }

    public void addSupplier(Supplier supplier) {
        if (supplier == null || !supplier.isValid()) {
            throw new IllegalArgumentException("Check supplier details.");
        }
        if (findSupplier(supplier.getSupplierId()) != null) {
            throw new BusinessRuleException("Supplier ID already exists.");
        }
        if (supplierRepository != null) {
            supplierRepository.insert(supplier);
        }
        data.addSupplier(supplier);
    }

    public void updateSupplier(int id, String name, String contact) {
        Supplier supplier = findSupplier(id);
        if (supplier == null) {
            throw new BusinessRuleException("Supplier not found.");
        }
        Supplier checked = new Supplier(id, name, contact);
        if (supplierRepository != null) {
            supplierRepository.update(checked);
        }
        supplier.setName(checked.getName());
        supplier.setContact(checked.getContact());
    }

    public void deleteSupplier(int id) {
        Supplier supplier = findSupplier(id);
        if (supplier == null) {
            throw new BusinessRuleException("Supplier not found.");
        }
        for (PurchaseOrder order : data.getOrders()) {
            if (order.getSupplierId() == id) {
                throw new BusinessRuleException("Cannot delete a supplier with orders.");
            }
        }
        if (supplierRepository != null) {
            supplierRepository.delete(id);
        }
        data.removeSupplier(supplier);
    }

    public Supplier registerSupplier(String name, String contact) {
        IntStream storedIds = getSuppliers().stream().mapToInt(Supplier::getSupplierId);
        int supplierId = Identifiers.nextAfter(IntStream.concat(storedIds, IntStream.of(lastAssignedId)));
        Supplier supplier = new Supplier(supplierId, name, contact);
        addSupplier(supplier);
        lastAssignedId = supplierId;
        return supplier;
    }
}
