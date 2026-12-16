package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.MongoSalesRepository;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SaleService {
    private final StoreData data;
    private final StoreService storeService;
    private final MongoSalesRepository salesRepository;
    private final String roleId;

    public SaleService(StoreData data, StoreService storeService) {
        this(data, storeService, null);
    }

    public SaleService(StoreData data, StoreService storeService, MongoSalesRepository salesRepository) {
        this(data, storeService, salesRepository, null);
    }

    private SaleService(StoreData data, StoreService storeService, MongoSalesRepository salesRepository,
            String roleId) {
        this.data = data;
        this.storeService = storeService;
        this.salesRepository = salesRepository;
        this.roleId = roleId;
    }

    SaleService withRole(String roleId) {
        return java.util.Objects.equals(this.roleId, roleId) ? this
                : new SaleService(data, storeService, salesRepository, roleId);
    }

    public Sale createDraftSale(LocalDate date, String seller, String paymentType, Integer customerId) {
        String effectiveSeller = "seller".equals(roleId) ? "EMPLOYEE" : seller;
        IntStream saleIds = data.getSales().stream().mapToInt(Sale::getSaleId);
        if (salesRepository != null) {
            saleIds = IntStream.concat(saleIds, IntStream.of(salesRepository.highestSaleId()));
        }
        int nextId = Identifiers.nextAfter(saleIds);
        if ("CREDIT".equalsIgnoreCase(paymentType != null ? paymentType.trim() : "")) {
            if (customerId == null || customerId <= 0) {
                throw new BusinessRuleException("Debe seleccionar un cliente registrado para una venta a crédito.");
            }
            Customer customer = requireCustomer(customerId);
            return customer.createCreditSale(nextId, date, effectiveSeller);
        }
        Sale sale = new Sale(nextId, date, effectiveSeller, paymentType);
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
        if ("seller".equals(roleId) && !"EMPLOYEE".equals(draft.getSeller())) {
            throw new BusinessRuleException("El vendedor debe registrar la venta como Empleado.");
        }
        int originalMovementCount = data.getMovements().size();
        draft.complete(data.getProducts(), data.getMovements());
        try {
            if (salesRepository != null) {
                salesRepository.insertCompleted(draft, data.getProducts());
            } else {
                for (Product product : data.getProducts()) {
                    if (draft.getProductQuantity(product.getProductCode()) > 0) {
                        storeService.persistProduct(product);
                    }
                }
            }
            data.getSales().add(draft);
        } catch (RuntimeException exception) {
            for (Product product : data.getProducts()) {
                int soldQuantity = draft.getProductQuantity(product.getProductCode());
                if (soldQuantity > 0) {
                    product.increaseStock(soldQuantity);
                }
            }
            while (data.getMovements().size() > originalMovementCount) {
                data.getMovements().remove(data.getMovements().size() - 1);
            }
            draft.rollbackCompletion();
            throw exception;
        }
    }

    public List<Sale> getSales() {
        return List.copyOf(data.getSales());
    }

    public List<Sale> getCompletedSales() {
        return data.getSales().stream()
                .filter(Sale::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Sale> getCompletedSalesByDate(LocalDate date) {
        if (!Validation.isValidDate(date)) {
            throw new BusinessRuleException("Ingrese una fecha válida con formato YYYY-MM-DD.");
        }
        return data.getSales().stream()
                .filter(sale -> sale.isCompleted() && sale.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public void deleteSale(int saleId) {
        if (!"admin".equals(roleId)) {
            throw new BusinessRuleException("Solo el administrador puede eliminar ventas.");
        }
        Sale sale = findSale(saleId);
        if (sale == null || !sale.isCompleted()) {
            throw new BusinessRuleException("No se encontró la venta seleccionada.");
        }
        if ("CREDIT".equals(sale.getPaymentType()) && data.getPayments().stream()
                .anyMatch(payment -> payment != null && payment.getCustomerId() == sale.getCustomerId())) {
            throw new BusinessRuleException("No se puede eliminar esta venta a crédito porque el cliente ya tiene abonos. "
                    + "Revise primero el saldo y los pagos registrados.");
        }

        List<SaleItem> applied = new ArrayList<>();
        try {
            for (SaleItem item : sale.getItems()) {
                Product product = storeService.findProduct(item.getProductCode());
                if (product == null) {
                    throw new BusinessRuleException("No se puede eliminar la venta porque falta el producto "
                            + item.getProductCode() + " en el inventario.");
                }
                product.increaseStock(item.getQuantity());
                applied.add(item);
            }
            if (salesRepository != null) {
                salesRepository.deleteCompleted(sale, data.getProducts());
            } else {
                for (SaleItem item : sale.getItems()) {
                    storeService.persistProduct(storeService.findProduct(item.getProductCode()));
                }
            }
            data.getSales().remove(sale);
        } catch (RuntimeException exception) {
            for (int i = applied.size() - 1; i >= 0; i--) {
                SaleItem item = applied.get(i);
                Product product = storeService.findProduct(item.getProductCode());
                if (product != null) product.decreaseStock(item.getQuantity());
            }
            throw exception;
        }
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
