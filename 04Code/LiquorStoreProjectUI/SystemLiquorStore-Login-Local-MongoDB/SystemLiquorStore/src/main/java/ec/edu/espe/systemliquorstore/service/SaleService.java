package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.util.List;
import java.util.stream.Collectors;

public class SaleService {
    private final StoreData data;
    private final StoreService storeService;

    public SaleService(StoreData data, StoreService storeService) {
        this.data = data;
        this.storeService = storeService;
    }

    public Sale createDraftSale(String date, String seller, String paymentType, Integer customerId) {
        int nextId = Identifiers.nextAfter(data.getSales().stream().mapToInt(Sale::getSaleId));
        if ("CREDIT".equalsIgnoreCase(paymentType != null ? paymentType.trim() : "")) {
            if (customerId == null || customerId <= 0) {
                throw new BusinessRuleException("Debe seleccionar un cliente registrado para una venta a crédito.");
            }
            Customer customer = requireCustomer(customerId);
            return customer.createCreditSale(nextId, date, seller);
        }
        Sale sale = new Sale(nextId, date, seller, paymentType);
        if (customerId != null && customerId > 0) {
            sale.assignCustomer(requireCustomer(customerId));
        }
        return sale;
    }

    public void addProductToSale(Sale draft, String productCode, int quantity) {
        if (draft == null) {
            throw new BusinessRuleException("No hay una venta activa.");
        }
        Product product = storeService.findProduct(productCode);
        if (product == null) {
            throw new BusinessRuleException("El producto no existe.");
        }
        draft.addProduct(product, quantity);
    }

    public void completeSale(Sale draft) {
        if (draft == null) {
            throw new BusinessRuleException("No hay una venta activa.");
        }
        draft.complete(data.getProducts(), data.getMovements());
        data.getSales().add(draft);
    }

    public List<Sale> getSales() {
        return List.copyOf(data.getSales());
    }

    public List<Sale> getCompletedSales() {
        return data.getSales().stream()
                .filter(Sale::isCompleted)
                .collect(Collectors.toList());
    }

    public Sale findSale(int saleId) {
        return data.getSales().stream()
                .filter(sale -> sale.getSaleId() == saleId)
                .findFirst()
                .orElse(null);
    }

    private Customer requireCustomer(int customerId) {
        Customer customer = storeService.findCustomer(customerId);
        if (customer == null) {
            throw new BusinessRuleException("El cliente no existe.");
        }
        return customer;
    }
}
