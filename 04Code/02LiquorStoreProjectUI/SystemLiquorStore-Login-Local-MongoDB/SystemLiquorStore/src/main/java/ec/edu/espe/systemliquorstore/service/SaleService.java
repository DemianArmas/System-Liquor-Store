package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.PaymentType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleCart;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.Seller;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.SalesRepository;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SaleService {
    private final StoreData data;
    private final ProductService products;
    private final CustomerService customers;
    private final SalesRepository salesRepository;
    private final Role role;

    public SaleService(StoreData data, ProductService products, CustomerService customers,
            SalesRepository salesRepository, Role role) {
        this.data = data;
        this.products = products;
        this.customers = customers;
        this.salesRepository = salesRepository;
        this.role = role;
    }

    SaleService withRole(Role role) {
        return this.role == role ? this : new SaleService(data, products, customers, salesRepository, role);
    }

    public Sale createDraftSale(LocalDate date, String seller, String paymentType, Integer customerId) {
        String effectiveSeller = role == Role.SELLER ? Seller.EMPLOYEE.name() : seller;
        IntStream saleIds = data.getSales().stream().mapToInt(Sale::getSaleId);
        if (salesRepository != null) {
            saleIds = IntStream.concat(saleIds, IntStream.of(salesRepository.highestSaleId()));
        }
        int nextId = Identifiers.nextAfter(saleIds);
        if (PaymentType.parse(paymentType) == PaymentType.CREDIT) {
            if (customerId == null || customerId <= 0) {
                throw new BusinessRuleException("Select a registered customer for credit sales.");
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
            throw new BusinessRuleException("No active sale.");
        }
        Product product = products.findProduct(productCode);
        if (product == null) {
            throw new BusinessRuleException("Product not found.");
        }
        draft.addProduct(product, quantity);
    }

    public void completeSale(Sale draft) {
        if (draft == null) {
            throw new BusinessRuleException("No active sale.");
        }
        if (role == Role.SELLER && draft.seller() != Seller.EMPLOYEE) {
            throw new BusinessRuleException("Sellers must record sales as Employee.");
        }
        draft.validateCompletion();
        if (findSale(draft.getSaleId()) != null) {
            throw new BusinessRuleException("Sale ID already exists.");
        }
        InventoryPosting posting = InventoryPosting.sale(data, draft, false);
        if (salesRepository != null) {
            salesRepository.insertCompleted(draft, posting.products(), posting.movements());
        }
        draft.complete();
        posting.apply(data);
        data.addSale(draft);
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
            throw new BusinessRuleException("Enter a valid date (YYYY-MM-DD).");
        }
        return data.getSales().stream()
                .filter(sale -> sale.isCompleted() && sale.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public void deleteSale(int saleId) {
        if (role != Role.ADMIN) {
            throw new BusinessRuleException("Only administrators can delete sales.");
        }
        Sale sale = findSale(saleId);
        if (sale == null || !sale.isCompleted()) {
            throw new BusinessRuleException("Sale not found.");
        }
        if (sale.paymentType() == PaymentType.CREDIT && data.getPayments().stream()
                .anyMatch(payment -> payment != null && payment.getCustomerId() == sale.getCustomerId())) {
            throw new BusinessRuleException("Cannot delete a credit sale with customer payments. "
                    + "Check the balance and recorded payments first.");
        }

        InventoryPosting posting = InventoryPosting.sale(data, sale, true);
        if (salesRepository != null) {
            salesRepository.deleteCompleted(sale, posting.products(), posting.movements());
        }
        posting.apply(data);
        data.removeSale(sale);
    }

    public Sale findSale(int saleId) {
        return data.getSales().stream()
                .filter(sale -> sale.getSaleId() == saleId)
                .findFirst()
                .orElse(null);
    }

    private Customer requireCustomer(int customerId) {
        Customer customer = customers.findCustomer(customerId);
        if (customer == null) {
            throw new BusinessRuleException("Customer not found.");
        }
        return customer;
    }

    public List<SaleItem> cartItems(SaleCart cart) {
        List<SaleItem> items = new ArrayList<>();
        for (SaleCart.Line line : cart.getLines()) {
            Product product = products.findProduct(line.productCode());
            if (product != null) {
                items.add(new SaleItem(product.getProductCode(), product.getName(), line.quantity(),
                        product.getPurchaseCost(), product.getSellingPrice()));
            }
        }
        return items;
    }

    public Sale prepareSale(SaleCart cart, LocalDate date, String seller, String paymentType,
            Integer customerId, LocalDate verifiedBirthDate) {
        if (cart.isEmpty()) {
            throw new BusinessRuleException("Add at least one product to the sale.");
        }
        if (verifiedBirthDate == null) {
            throw new BusinessRuleException("Verify that the customer is at least 18 before completing the sale.");
        }
        Sale draft = createDraftSale(date, seller, paymentType, customerId);
        for (SaleCart.Line line : cart.getLines()) {
            addProductToSale(draft, line.productCode(), line.quantity());
        }
        if (cart.getDiscountPercentage() > 0) {
            draft.applyDiscount(cart.getDiscountPercentage());
        }
        draft.confirmAge(verifiedBirthDate);
        return draft;
    }
}
