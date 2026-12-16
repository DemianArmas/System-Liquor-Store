package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleCart;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.SalesHistoryView;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.SaleFrame;
import java.awt.Component;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class SaleFrameController {

    private final StoreController store;
    private final ApplicationServices services;
    private final SaleCart cart = new SaleCart();
    private final SalesHistoryController history;
    private SaleFrame view;
    private LocalDate verifiedBirthDate;

    public SaleFrameController() {
        this(ApplicationServices.inMemory());
    }

    public SaleFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
        this.history = new SalesHistoryController(services);
    }

    public void initialize(SaleFrame view, SalesHistoryView historyView) {
        this.view = view;
        view.setDate(Formatting.today());
        view.resetDiscount();
        refreshCombos();
        refreshCartAndTotals();
        history.initialize(view, historyView, this::refreshCombos);
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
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
        view.showAgeStatus("Edad no verificada (Requerido 18+)", false);
    }

    private void refreshCartAndTotals() {
        List<SaleItem> items = getCartItems();
        view.showCart(items, cart.summarize(items), cart.getDiscountPercentage());
    }

    private void refreshCombos() {
        view.showOptions(!services.isSeller(), store.getCustomers(), store.getProducts());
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
        Sale completed = completeSale(view, Validation.parseDate(view.date()), view.seller(),
                view.paymentType(), view.customerId());
        if (completed != null) {
            resetForm();
            refreshCombos();
            history.refresh();
        }
    }

    public List<SaleItem> getCartItems() {
        List<SaleItem> items = new ArrayList<>();
        for (SaleCart.Line line : cart.getLines()) {
            Product product = store.findProduct(line.productCode());
            if (product != null) {
                items.add(new SaleItem(product.getProductCode(), product.getName(), line.quantity(),
                        product.getPurchaseCost(), product.getSellingPrice()));
            }
        }
        return items;
    }

    public boolean addProduct(Component parent, String code, String quantityText) {
        if (code == null) {
            ViewDialogs.warn(parent, "Seleccione un producto disponible.");
            return false;
        }
        try {
            int quantity = Integer.parseInt(quantityText.trim());
            Product product = store.findProduct(code);
            if (product == null) {
                ViewDialogs.warn(parent, "El producto no existe.");
                return false;
            }
            cart.add(product, quantity);
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "Ingrese una cantidad entera válida.");
            return false;
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean removeProduct(Component parent, int row) {
        try {
            cart.remove(row);
            return true;
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean applyDiscount(Component parent, String percentageText) {
        try {
            double percentage = Double.parseDouble(percentageText.trim());
            cart.applyDiscount(percentage);
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "Ingrese un porcentaje de descuento numérico válido.");
            return false;
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public String verifyAge(Component parent, LocalDate date, LocalDate birthDate) {
        try {
            if (!Validation.isValidDate(date)) {
                throw new IllegalArgumentException("Ingrese una fecha de venta válida (YYYY-MM-DD).");
            }
            Sale temporary = new Sale(1, date, "OWNER", "CASH");
            int age = temporary.calculateAge(birthDate);
            temporary.confirmAge(birthDate);
            verifiedBirthDate = birthDate;
            return "Edad verificada: " + age + " años (Apto 18+)";
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            verifiedBirthDate = null;
            ViewDialogs.warn(parent, exception.getMessage());
            return "No apto: " + exception.getMessage();
        }
    }

    public Sale completeSale(Component parent, LocalDate date, String seller, String paymentType, Integer customerId) {
        if (cart.isEmpty()) {
            ViewDialogs.warn(parent, "Agregue al menos un producto al detalle de venta.");
            return null;
        }
        try {
            Sale draft = store.createDraftSale(date, seller, paymentType, customerId);
            for (SaleCart.Line line : cart.getLines()) {
                store.addProductToSale(draft, line.productCode(), line.quantity());
            }
            if (cart.getDiscountPercentage() > 0) {
                draft.applyDiscount(cart.getDiscountPercentage());
            }
            if (verifiedBirthDate != null) {
                draft.confirmAge(verifiedBirthDate);
            } else {
                throw new BusinessRuleException("Debe verificar que el cliente tenga al menos 18 años antes de completar la venta.");
            }
            if (!ViewDialogs.confirm(parent, "¿Completar venta por " + Formatting.money(draft.calculateTotal()) + "?")) {
                return null;
            }
            store.completeSale(draft);
            String invoiceNotice = "";
            if (draft.calculateTotal() >= 50.0) {
                try {
                    Customer customer = draft.getCustomerId() > 0 ? store.findCustomer(draft.getCustomerId()) : null;
                    String name = customer == null ? "Consumidor Final" : customer.getName();
                    Path invoice = store.generateInvoice(draft, name);
                    invoiceNotice = "\nFactura PDF automática: " + invoice.toAbsolutePath();
                } catch (IOException | RuntimeException invoiceError) {
                    invoiceNotice = "\nLa venta quedó guardada, pero no se pudo generar su factura PDF: " + invoiceError.getMessage();
                }
            }
            ViewDialogs.info(parent, "Venta #" + draft.getSaleId() + " registrada. Total: "
                    + Formatting.money(draft.calculateTotal())
                    + " | Ganancia bruta: " + Formatting.money(draft.calculateGrossProfit()) + invoiceNotice);
            resetSale();
            return draft;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
        } catch (RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo guardar la venta en MongoDB. Verifique la conexión y vuelva a intentar.\n"
                    + exception.getMessage());
        }
        return null;
    }

    public void resetSale() {
        cart.clear();
        verifiedBirthDate = null;
    }
}
