package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.ProductFrame;
import ec.edu.espe.systemliquorstore.view.TableSorting;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import java.math.BigInteger;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Owns product form actions, selection, and table presentation. */
public final class ProductFrameController {
    private static final int CODE_COLUMN_INDEX = 0;
    private final ProductFrame view;
    private final StoreController store;
    private final JTextField txtCode, txtName, txtCost, txtPrice, txtStock, txtMinStock, txtDate;
    private final JTable tblProduct;
    private DefaultTableModel tableModel;

    public ProductFrameController(ApplicationServices services, ProductFrame view, JTextField txtCode,
            JTextField txtName, JTextField txtCost, JTextField txtPrice, JTextField txtStock,
            JTextField txtMinStock, JTextField txtDate, JTable tblProduct) {
        this.view = view;
        this.store = new StoreController(services);
        this.txtCode = txtCode; this.txtName = txtName; this.txtCost = txtCost; this.txtPrice = txtPrice;
        this.txtStock = txtStock; this.txtMinStock = txtMinStock; this.txtDate = txtDate; this.tblProduct = tblProduct;
    }

    public void initialize() {
        tableModel = (DefaultTableModel) tblProduct.getModel();
        tblProduct.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProduct.getTableHeader().setReorderingAllowed(false);
        tblProduct.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tblProduct.getSelectedRow() >= 0) populateFormFromSelectedRow();
        });
        txtDate.setText(ViewDialogs.today());
        refreshProductTable();
    }

    private String getSelectedProductCode() {
        int row = TableSorting.selectedModelRow(tblProduct);
        return row < 0 ? null : String.valueOf(tableModel.getValueAt(row, CODE_COLUMN_INDEX));
    }

    private void populateFormFromSelectedRow() {
        String code = getSelectedProductCode();
        Product product = code == null ? null : store.findProduct(code);
        if (product == null) return;
        txtCode.setText(product.getProductCode()); txtCode.setEnabled(false);
        txtName.setText(product.getName());
        txtCost.setText(String.format(Locale.US, "%.2f", product.getPurchaseCost()));
        txtPrice.setText(String.format(Locale.US, "%.2f", product.getSellingPrice()));
        txtStock.setText(String.valueOf(product.getStock())); txtStock.setEnabled(false);
        txtMinStock.setText(String.valueOf(product.getMinimumStock()));
    }

    public void clearInputFields() {
        txtCode.setText(""); txtCode.setEnabled(true); txtName.setText(""); txtCost.setText("");
        txtPrice.setText(""); txtStock.setText(""); txtStock.setEnabled(true); txtMinStock.setText("");
        txtDate.setText(ViewDialogs.today()); tblProduct.clearSelection(); txtCode.requestFocus();
    }

    private void refreshProductTable() {
        tableModel.setRowCount(0);
        var products = store.getProducts();
        for (Product product : products) tableModel.addRow(new Object[]{product.getProductCode(),
            product.getName(), String.format(Locale.US, "%.2f", product.getPurchaseCost()),
            String.format(Locale.US, "%.2f", product.getSellingPrice()), product.getStock(), product.getMinimumStock(),
            product.isLowStock() ? "STOCK BAJO" : "Normal"});
        BigInteger lastCode = products.stream().map(Product::getProductCode)
                .filter(code -> code.matches("[0-9]+")).map(BigInteger::new)
                .max(BigInteger::compareTo).orElse(BigInteger.ZERO);
        view.showNextProductCode(lastCode.add(BigInteger.ONE).toString());
    }

    public void registerProduct() {
        String code = txtCode.getText(), name = txtName.getText(), date = txtDate.getText().trim();
        if (!Validation.isText(code) || !Validation.isText(name)) { ViewDialogs.warn(view, "El código y el nombre del producto son obligatorios."); return; }
        if (!Validation.isValidDate(date)) { ViewDialogs.warn(view, "Ingrese una fecha válida con formato YYYY-MM-DD."); return; }
        try {
            Product product = new Product(code, name, Double.parseDouble(txtCost.getText().trim()),
                    Double.parseDouble(txtPrice.getText().trim()), Integer.parseInt(txtStock.getText().trim()),
                    Integer.parseInt(txtMinStock.getText().trim()));
            if (!ViewDialogs.confirm(view, "¿Desea registrar el producto " + product.getProductCode() + "?")) return;
            store.registerProduct(product, date); clearInputFields(); refreshProductTable();
            ViewDialogs.info(view, "Producto registrado correctamente (stock inicial: " + product.getStock() + ").");
        } catch (NumberFormatException exception) { ViewDialogs.warn(view, "Revise los valores numéricos de costo, precio, stock y mínimo."); }
        catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
    }

    public void updateProduct() {
        String code = getSelectedProductCode();
        if (code == null) { ViewDialogs.warn(view, "Seleccione un producto de la tabla."); return; }
        String name = txtName.getText();
        if (!Validation.isText(name)) { ViewDialogs.warn(view, "El nombre del producto es obligatorio."); return; }
        try {
            double cost = Double.parseDouble(txtCost.getText().trim()), price = Double.parseDouble(txtPrice.getText().trim());
            int minimum = Integer.parseInt(txtMinStock.getText().trim());
            if (!ViewDialogs.confirm(view, "¿Desea actualizar el producto " + code + "?")) return;
            store.updateProduct(code, name, cost, price, minimum); clearInputFields(); refreshProductTable();
            ViewDialogs.info(view, "Producto actualizado correctamente.");
        } catch (NumberFormatException exception) { ViewDialogs.warn(view, "Revise los valores numéricos de costo, precio y stock mínimo."); }
        catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
    }

    public void deleteProduct() {
        String code = getSelectedProductCode();
        if (code == null) { ViewDialogs.warn(view, "Seleccione un producto de la tabla."); return; }
        if (!ViewDialogs.confirm(view, "¿Desea eliminar el producto " + code + "?")) return;
        try { store.deleteProduct(code); clearInputFields(); refreshProductTable(); ViewDialogs.info(view, "Producto eliminado correctamente."); }
        catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
    }
}
