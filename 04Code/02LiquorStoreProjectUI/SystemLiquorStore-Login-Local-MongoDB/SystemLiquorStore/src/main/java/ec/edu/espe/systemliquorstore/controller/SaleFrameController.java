package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.AgePolicy;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.PaymentType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleCart;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.SaleTotals;
import ec.edu.espe.systemliquorstore.model.Seller;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.SaleView;
import ec.edu.espe.systemliquorstore.port.SalesHistoryPanel;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiFunction;

public final class SaleFrameController extends ScreenController {

    private final SaleCart cart = new SaleCart();
    private final SalesHistoryController history;
    private SaleView view;
    private LocalDate verifiedBirthDate;

    public SaleFrameController() {
        this(ApplicationServices.inMemory());
    }

    public SaleFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public SaleFrameController(ApplicationServices services, Navigator navigator) {
        this(services, navigator, SalesHistoryController::new);
    }

    public SaleFrameController(ApplicationServices services, Navigator navigator,
            BiFunction<ApplicationServices, Navigator, SalesHistoryController> factory) {
        super(services, navigator);
        this.history = factory.apply(services, navigator);
    }

    public void initialize(SaleView view, SalesHistoryPanel historyView) {
        this.view = view;
        view.setDate(Formatting.today());
        view.resetDiscount();
        refreshCombos();
        refreshCartAndTotals();
        history.initialize(view, historyView, this::refreshCombos);
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void resetForm() {
        cart.clear();
        view.clearQuantity();
        view.clearBirthDate();
        view.resetDiscount();
        view.setDate(Formatting.today());
        clearAgeVerification();
        refreshCartAndTotals();
    }

    public void clearAgeVerification() {
        verifiedBirthDate = null;
        view.showAgeStatus("Age not verified (18+ required)", false);
    }

    private void refreshCartAndTotals() {
        List<SaleItem> items = services.sales().cartItems(cart);
        view.clearCart();
        for (SaleItem item : items) {
            view.addCartRow(itemRow(item));
        }
        SaleTotals summary = cart.summarize(items);
        String discount = "Discount (" + Formatting.percentage(cart.getDiscountPercentage()) + "): "
                + Formatting.money(summary.discount());
        String profit = Formatting.money(summary.profit()) + " (" + Formatting.decimal(summary.margin()) + "%)";
        view.showTotals(Formatting.money(summary.subtotal()), discount, Formatting.money(summary.total()), profit);
    }

    static Object[] itemRow(SaleItem item) {
        return new Object[]{item.getProductCode(), item.getProductName(), item.getQuantity(),
                Formatting.decimal(item.getUnitSellingPrice()), Formatting.decimal(item.calculateSubtotal())};
    }

    private void refreshCombos() {
        boolean canSelectSeller = !services.isSeller();
        String[] sellers = canSelectSeller ? new String[]{Seller.OWNER.name() + " - Owner", Seller.EMPLOYEE.name() + " - Employee"}
                : new String[]{Seller.EMPLOYEE.name() + " - Employee"};
        view.setSellers(sellers, canSelectSeller);
        view.setPaymentTypes(new String[]{PaymentType.CASH.name() + " - Cash", PaymentType.CREDIT.name() + " - Credit"});
        view.clearOptions();
        view.addCustomer("0 - Walk-in customer");
        for (Customer customer : services.customers().getCustomers()) {
            String label = customer.getCustomerId() + " - " + customer.getName();
            if (!customer.getNationalId().isEmpty()) {
                label += " (" + customer.getNationalId() + ")";
            }
            view.addCustomer(label);
        }
        for (Product product : services.products().getProducts()) {
            view.addProduct(product.getProductCode() + " - " + product.getName()
                    + " (Stock: " + product.getStock() + " | " + Formatting.money(product.getSellingPrice()) + ")");
        }
    }

    public void verifyAgeForm() {
        String status = verifyAge(view, Validation.parseDate(view.date()),
                Validation.parseDate(view.birthDate()));
        view.showAgeStatus(status, verifiedBirthDate != null);
    }

    public void addProductForm() {
        if (addProduct(view, view.selectedProductCode(), view.quantity())) {
            view.clearQuantity();
            refreshCartAndTotals();
        }
    }

    public void removeProductForm() {
        if (removeProduct(view, view.selectedCartRow())) {
            refreshCartAndTotals();
        }
    }

    public void applyDiscountForm() {
        if (applyDiscount(view, view.discount())) {
            refreshCartAndTotals();
        }
    }

    public void completeSaleForm() {
        Integer customerId = view.customerId();
        Sale completed = completeSale(view, Validation.parseDate(view.date()), view.seller(),
                view.paymentType(), customerId == null ? 0 : customerId);
        if (completed != null) {
            resetForm();
            refreshCombos();
            history.refresh();
        }
    }

    public boolean addProduct(Screen parent, String code, String quantityText) {
        if (code == null) {
            dialogs.warn(parent, "Select an available product.");
            return false;
        }
        try {
            int quantity = Integer.parseInt(quantityText.trim());
            Product product = services.products().findProduct(code);
            if (product == null) {
                dialogs.warn(parent, "Product not found.");
                return false;
            }
            cart.add(product, quantity);
            return true;
        } catch (NumberFormatException exception) {
            dialogs.warn(parent, "Enter a valid whole number.");
            return false;
        } catch (IllegalArgumentException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean removeProduct(Screen parent, int row) {
        try {
            cart.remove(row);
            return true;
        } catch (IllegalArgumentException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean applyDiscount(Screen parent, String percentageText) {
        try {
            double percentage = Double.parseDouble(percentageText.trim());
            cart.applyDiscount(percentage);
            return true;
        } catch (NumberFormatException exception) {
            dialogs.warn(parent, "Enter a valid discount percentage.");
            return false;
        } catch (IllegalArgumentException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public String verifyAge(Screen parent, LocalDate date, LocalDate birthDate) {
        try {
            if (!Validation.isValidDate(date)) {
                throw new IllegalArgumentException("Enter a valid sale date (YYYY-MM-DD).");
            }
            int age = AgePolicy.requireAdult(date, birthDate);
            verifiedBirthDate = birthDate;
            return "Age verified: " + age + " years (18+)";
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            verifiedBirthDate = null;
            dialogs.warn(parent, exception.getMessage());
            return "Not eligible: " + exception.getMessage();
        }
    }

    public Sale completeSale(Screen parent, LocalDate date, String seller, String paymentType, Integer customerId) {
        try {
            Sale draft = services.sales().prepareSale(cart, date, seller, paymentType, customerId, verifiedBirthDate);
            if (!dialogs.confirm(parent, "Complete the sale for " + Formatting.money(draft.calculateTotal()) + "?")) {
                return null;
            }
            services.sales().completeSale(draft);
            String invoiceNotice = automaticInvoiceNotice(draft);
            dialogs.info(parent, "Sale #" + draft.getSaleId() + " recorded. Total: "
                    + Formatting.money(draft.calculateTotal())
                    + " | Gross profit: " + Formatting.money(draft.calculateGrossProfit()) + invoiceNotice);
            resetSale();
            return draft;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
        } catch (DataAccessException exception) {
            dialogs.databaseError(parent, exception);
        }
        return null;
    }

    public void resetSale() {
        cart.clear();
        verifiedBirthDate = null;
    }

    private String automaticInvoiceNotice(Sale sale) {
        if (!services.invoices().requiresInvoice(sale)) {
            return "";
        }
        try {
            Customer customer = services.customers().findCustomer(sale.getCustomerId());
            String name = customer == null ? "Walk-in customer" : customer.getName();
            Path invoice = services.invoices().generate(sale, name);
            return "\nAutomatic PDF invoice: " + invoice.toAbsolutePath();
        } catch (IOException | RuntimeException exception) {
            return "\nSale saved. Could not generate PDF invoice: " + exception.getMessage();
        }
    }
}
