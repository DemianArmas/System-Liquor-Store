package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Supplier;
import java.util.stream.IntStream;

public class SupplierService {
    private final StoreService storeService;
    private int lastAssignedId;

    public SupplierService(StoreService storeService) {
        this.storeService = storeService;
    }

    public Supplier registerSupplier(String name, String contact) {
        IntStream storedIds = storeService.getSuppliers().stream().mapToInt(Supplier::getSupplierId);
        int supplierId = Identifiers.nextAfter(IntStream.concat(storedIds, IntStream.of(lastAssignedId)));
        Supplier supplier = new Supplier(supplierId, name, contact);
        storeService.addSupplier(supplier);
        lastAssignedId = supplierId;
        return supplier;
    }
}
