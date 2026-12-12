package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.ProductFrame;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;

public final class ProductFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private ProductFrame view;

    public ProductFrameController() {
        this(ApplicationServices.inMemory());
    }

    public ProductFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(ProductFrame view) {
        this.view = view;
        view.setDate(Formatting.today());
        refreshProductTable();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public void selectProduct() {
        String code = view.selectedProductCode();
        Product product = code == null ? null : store.findProduct(code);
        if (product == null) {
            return;
        }
        view.showProduct(product);
    }

    public void clear() {
        view.clearFields();
        view.setDate(Formatting.today());
    }

    private void refreshProductTable() {
        List<Product> products = store.getProducts();
        view.showProducts(products);
        BigInteger lastCode = products.stream()
                .map(Product::getProductCode)
                .filter(code -> code.matches("[0-9]+"))
                .map(BigInteger::new)
                .max(BigInteger::compareTo)
                .orElse(BigInteger.ZERO);
        view.showNextProductCode(lastCode.add(BigInteger.ONE).toString());
    }

    public void registerProduct() {
        String code = view.productCode();
        String name = view.productName();
        LocalDate date = Validation.parseDate(view.date());
        if (!Validation.isText(code) || !Validation.isText(name)) {
            ViewDialogs.warn(view, "El código y el nombre del producto son obligatorios.");
            return;
        }
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(view, "Ingrese una fecha válida con formato YYYY-MM-DD.");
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
            if (!ViewDialogs.confirm(view, "¿Desea registrar el producto " + product.getProductCode() + "?")) {
                return;
            }
            store.registerProduct(product, date);
            clear();
            refreshProductTable();
            ViewDialogs.info(view, "Producto registrado correctamente (stock inicial: " + product.getStock() + ").");
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "Revise los valores numéricos de costo, precio, stock y mínimo.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }

    public void updateProduct() {
        String code = view.selectedProductCode();
        if (code == null) {
            ViewDialogs.warn(view, "Seleccione un producto de la tabla.");
            return;
        }
        String name = view.productName();
        if (!Validation.isText(name)) {
            ViewDialogs.warn(view, "El nombre del producto es obligatorio.");
            return;
        }
        try {
            double cost = Double.parseDouble(view.purchaseCost().trim());
            double price = Double.parseDouble(view.price().trim());
            int minimum = Integer.parseInt(view.minimumStock().trim());
            if (!ViewDialogs.confirm(view, "¿Desea actualizar el producto " + code + "?")) {
                return;
            }
            store.updateProduct(code, name, cost, price, minimum);
            clear();
            refreshProductTable();
            ViewDialogs.info(view, "Producto actualizado correctamente.");
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "Revise los valores numéricos de costo, precio y stock mínimo.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }

    public void deleteProduct() {
        String code = view.selectedProductCode();
        if (code == null) {
            ViewDialogs.warn(view, "Seleccione un producto de la tabla.");
            return;
        }
        if (!ViewDialogs.confirm(view, "¿Desea eliminar el producto " + code + "?")) {
            return;
        }
        try {
            store.deleteProduct(code);
            clear();
            refreshProductTable();
            ViewDialogs.info(view, "Producto eliminado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }
}
