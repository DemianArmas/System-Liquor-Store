package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.ProductView;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.List;

public final class ProductFrameController extends ScreenController {

    private ProductView view;

    public ProductFrameController() {
        this(ApplicationServices.inMemory());
    }

    public ProductFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public ProductFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(ProductView view) {
        this.view = view;
        view.setDate(Formatting.today());
        refreshProductTable();
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void selectProduct() {
        String code = view.selectedProductCode();
        Product product = code == null ? null : services.products().findProduct(code);
        if (product == null) {
            return;
        }
        view.showProduct(product.getProductCode(), product.getName(), Formatting.decimal(product.getPurchaseCost()),
                Formatting.decimal(product.getSellingPrice()), Integer.toString(product.getStock()),
                Integer.toString(product.getMinimumStock()));
    }

    public void clear() {
        view.clearFields();
        view.setDate(Formatting.today());
    }

    private void refreshProductTable() {
        List<Product> products = services.products().getProducts();
        view.clearProducts();
        for (Product product : products) {
            view.addProductRow(product.getProductCode(), product.getName(),
                    Formatting.decimal(product.getPurchaseCost()), Formatting.decimal(product.getSellingPrice()),
                    product.getStock(), product.getMinimumStock(), product.isLowStock() ? "LOW STOCK" : "Normal");
        }
        view.showNextProductCode(services.products().nextCode());
    }

    public void registerProduct() {
        String code = view.productCode();
        String name = view.productName();
        LocalDate date = Validation.parseDate(view.date());
        if (!Validation.isText(code) || !Validation.isText(name)) {
            dialogs.warn(view, "Enter a product code and name.");
            return;
        }
        if (!Validation.isValidDate(date)) {
            dialogs.warn(view, "Enter a date in YYYY-MM-DD format.");
            return;
        }
        try {
            Product product = new Product(
                    code,
                    name,
                    Double.parseDouble(view.purchaseCost().trim()),
                    Double.parseDouble(view.price().trim()),
                    Integer.parseInt(view.stock().trim()),
                    Integer.parseInt(view.minimumStock().trim())
            );
            if (!dialogs.confirm(view, "Register product " + product.getProductCode() + "?")) {
                return;
            }
            services.inventory().registerProduct(product, date);
            clear();
            refreshProductTable();
            dialogs.info(view, "Product registered (initial stock: " + product.getStock() + ").");
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Check the cost, price, stock and minimum quantities.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }

    public void updateProduct() {
        String code = view.selectedProductCode();
        if (code == null) {
            dialogs.warn(view, "Select a product first.");
            return;
        }
        String name = view.productName();
        if (!Validation.isText(name)) {
            dialogs.warn(view, "Enter a product name.");
            return;
        }
        try {
            double cost = Double.parseDouble(view.purchaseCost().trim());
            double price = Double.parseDouble(view.price().trim());
            int minimum = Integer.parseInt(view.minimumStock().trim());
            if (!dialogs.confirm(view, "Update product " + code + "?")) {
                return;
            }
            services.products().updateProduct(code, name, cost, price, minimum);
            clear();
            refreshProductTable();
            dialogs.info(view, "Product updated.");
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Check the cost, price and minimum stock.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }

    public void deleteProduct() {
        String code = view.selectedProductCode();
        if (code == null) {
            dialogs.warn(view, "Select a product first.");
            return;
        }
        if (!dialogs.confirm(view, "Delete product " + code + "?")) {
            return;
        }
        try {
            services.products().deleteProduct(code);
            clear();
            refreshProductTable();
            dialogs.info(view, "Product deleted.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }
}
