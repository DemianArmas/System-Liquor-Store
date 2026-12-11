package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.SaleFrame;
import ec.edu.espe.systemliquorstore.view.TableSorting;
import java.awt.Component;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Handles sale workflow, cart state, validation, and user feedback. */
public final class SaleFrameController {
    public record CartLine(String productCode, int quantity) { }
    public record CartSummary(double subtotal, double discount, double total, double profit, double margin) { }
    private final StoreController store;
    private final ApplicationServices services;
    private final List<CartLine> cart = new ArrayList<>();
    private double discountPercentage;
    private String verifiedBirthDate;
    private String activeSalesDate = "";
    private Component view;
    private Runnable onSaleDeleted;
    private JTextField date,birthDate,quantity,discount,searchDate;
    private JComboBox<String> sellerCombo,paymentCombo,customerCombo,productCombo;
    private JTable cartTable,salesTable,detailsTable;
    private JLabel ageStatus,subtotalLabel,discountLabel,totalLabel,profitLabel;
    private JTextArea saleSummary; private JButton invoiceButton,deleteButton;
    private DefaultTableModel cartModel,salesModel,detailsModel; private List<Sale> displayedSales=List.of();

    public SaleFrameController(ApplicationServices services) {
        this.services = services;
        store = new StoreController(services);
    }
    public void bind(SaleFrame view,JTextField date,JTextField birthDate,JTextField quantity,JTextField discount,JTextField searchDate,
            JComboBox<String> sellerCombo,JComboBox<String> paymentCombo,JComboBox<String> customerCombo,JComboBox<String> productCombo,
            JTable cartTable,JTable salesTable,JTable detailsTable,JLabel ageStatus,JLabel subtotalLabel,JLabel discountLabel,JLabel totalLabel,JLabel profitLabel,JTextArea saleSummary,JButton invoiceButton,JButton deleteButton){
        this.date=date;this.birthDate=birthDate;this.quantity=quantity;this.discount=discount;this.sellerCombo=sellerCombo;this.paymentCombo=paymentCombo;this.customerCombo=customerCombo;this.productCombo=productCombo;this.cartTable=cartTable;this.ageStatus=ageStatus;this.subtotalLabel=subtotalLabel;this.discountLabel=discountLabel;this.totalLabel=totalLabel;this.profitLabel=profitLabel;cartModel=(DefaultTableModel)cartTable.getModel();
        bindHistory(view, searchDate, salesTable, detailsTable, saleSummary, invoiceButton, deleteButton, this::refreshCombos);
    }
    public void bindHistory(Component view, JTextField searchDate, JTable salesTable, JTable detailsTable,
            JTextArea saleSummary, JButton invoiceButton, JButton deleteButton, Runnable onSaleDeleted) {
        this.view = view;
        this.searchDate = searchDate;
        this.salesTable = salesTable;
        this.detailsTable = detailsTable;
        this.saleSummary = saleSummary;
        this.invoiceButton = invoiceButton;
        this.deleteButton = deleteButton;
        this.onSaleDeleted = onSaleDeleted;
        salesModel = (DefaultTableModel) salesTable.getModel();
        detailsModel = (DefaultTableModel) detailsTable.getModel();
    }

    public void initialize() {
        date.setText(ViewDialogs.today());
        discount.setText("0");
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        refreshCombos();
        refreshCartAndTotals();
        initializeHistory();
    }

    public void initializeHistory() {
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        salesTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) showSelectedSaleDetails();
        });
        clearSelectedSaleDetails("Seleccione una venta para ver sus datos completos.");
        refreshSalesTable();
    }
    private String selectedCode(JComboBox<String> c){Object x=c.getSelectedItem();if(x==null)return null;String s=x.toString();int i=s.indexOf(" - ");return i>0?s.substring(0,i).trim():s.trim();}
    private Integer selectedId(JComboBox<String> c){String s=selectedCode(c);try{return s==null?0:Integer.valueOf(s);}catch(NumberFormatException e){return 0;}}
    private Sale selectedSale(){int row=salesTable.getSelectedRow();if(row<0)return null;int modelRow=salesTable.convertRowIndexToModel(row);return modelRow>=0&&modelRow<displayedSales.size()?displayedSales.get(modelRow):null;}
    private String customerName(Sale s){if(s.getCustomerId()<=0)return "Consumidor Final";var c=store.findCustomer(s.getCustomerId());return c==null?"Cliente #"+s.getCustomerId():c.getName();}
    public void resetForm(){resetSale();quantity.setText("");birthDate.setText("");discount.setText("0");date.setText(ViewDialogs.today());clearAgeVerification();refreshCartAndTotals();}
    public void clearAgeVerification() {
        verifiedBirthDate = null;
        ageStatus.setForeground(new java.awt.Color(180, 35, 24));
        ageStatus.setText("Edad no verificada (Requerido 18+)");
    }
    private void refreshCartAndTotals(){cartModel.setRowCount(0);for(SaleItem i:getCartItems())cartModel.addRow(new Object[]{i.getProductCode(),i.getProductName(),i.getQuantity(),String.format(Locale.US,"%.2f",i.getUnitSellingPrice()),String.format(Locale.US,"%.2f",i.calculateSubtotal())});CartSummary s=getCartSummary();subtotalLabel.setText("Subtotal: "+ViewDialogs.money(s.subtotal()));discountLabel.setText("Descuento ("+String.format(Locale.US,"%.1f",discountPercentage)+"%): "+ViewDialogs.money(s.discount()));totalLabel.setText("TOTAL A PAGAR: "+ViewDialogs.money(s.total()));profitLabel.setText("Ganancia Bruta: "+ViewDialogs.money(s.profit())+" ("+String.format(Locale.US,"%.2f",s.margin())+"%)");}
    private void refreshCombos() {
        sellerCombo.removeAllItems();
        if (!services.isSeller()) sellerCombo.addItem("OWNER - Propietario");
        sellerCombo.addItem("EMPLOYEE - Empleado");
        sellerCombo.setEnabled(!services.isSeller());
        paymentCombo.removeAllItems();
        paymentCombo.addItem("CASH - Contado");
        paymentCombo.addItem("CREDIT - Crédito");
        customerCombo.removeAllItems();
        customerCombo.addItem("0 - Consumidor Final");
        for (var customer : store.getCustomers()) {
            String cedula = customer.getCedula();
            String label = customer.getCustomerId() + " - " + customer.getName();
            customerCombo.addItem(cedula.isEmpty() ? label : label + " (" + cedula + ")");
        }
        productCombo.removeAllItems();
        for (Product product : store.getProducts()) {
            productCombo.addItem(product.getProductCode() + " - " + product.getName()
                    + " (Stock: " + product.getStock() + " | " + ViewDialogs.money(product.getSellingPrice()) + ")");
        }
    }
    private void refreshSalesTable(){salesModel.setRowCount(0);displayedSales=activeSalesDate.isBlank()?store.getCompletedSales():store.getCompletedSalesByDate(activeSalesDate);for(Sale s:displayedSales)salesModel.addRow(new Object[]{s.getSaleId(),s.getDate(),"OWNER".equals(s.getSeller())?"Propietario":"Empleado","CASH".equals(s.getPaymentType())?"Contado":"Crédito",customerName(s),String.format(Locale.US,"%.1f%%",s.getDiscountPercentage()),String.format(Locale.US,"%.2f",s.getTotalAmount()),String.format(Locale.US,"%.2f",s.calculateGrossProfit())});if(displayedSales.isEmpty())clearSelectedSaleDetails("No hay ventas para la fecha indicada.");}
    private void clearSelectedSaleDetails(String message){saleSummary.setText(message);detailsModel.setRowCount(0);invoiceButton.setEnabled(false);deleteButton.setEnabled(false);}
    private void showSelectedSaleDetails(){Sale s=selectedSale();if(s==null){clearSelectedSaleDetails("Seleccione una venta para ver sus datos completos.");return;}saleSummary.setText("Venta #"+s.getSaleId()+"    Fecha: "+s.getDate()+"\nVendedor: "+s.getSeller()+"    Pago: "+s.getPaymentType()+"\nCliente: "+customerName(s)+"    Edad verificada: "+(s.isAgeVerified()?"Sí":"No")+"\nSubtotal: "+ViewDialogs.money(s.getSubtotal())+"    Descuento: "+String.format(Locale.US,"%.1f%%",s.getDiscountPercentage())+" ("+ViewDialogs.money(s.getDiscountAmount())+")    Total: "+ViewDialogs.money(s.getTotalAmount())+"    Ganancia bruta: "+ViewDialogs.money(s.calculateGrossProfit()));detailsModel.setRowCount(0);for(SaleItem i:s.getItems())detailsModel.addRow(new Object[]{i.getProductCode(),i.getProductName(),i.getQuantity(),String.format(Locale.US,"%.2f",i.getUnitSellingPrice()),String.format(Locale.US,"%.2f",i.calculateSubtotal())});invoiceButton.setEnabled(true);deleteButton.setEnabled(services.isAdministrator());}
    public void verifyAgeForm(){String status=verifyAge(view,date.getText().trim(),birthDate.getText().trim());ageStatus.setForeground(status.startsWith("Edad verificada:")?new java.awt.Color(25,135,84):new java.awt.Color(180,35,24));ageStatus.setText(status);}
    public void addProductForm(){if(addProduct(view,selectedCode(productCombo),quantity.getText())){quantity.setText("");refreshCartAndTotals();}}
    public void removeProductForm() {
        if (removeProduct(view, TableSorting.selectedModelRow(cartTable))) refreshCartAndTotals();
    }
    public void applyDiscountForm(){if(applyDiscount(view,discount.getText()))refreshCartAndTotals();}
    public void completeSaleForm(){Sale s=completeSale(view,date.getText().trim(),selectedCode(sellerCombo),selectedCode(paymentCombo),selectedId(customerCombo));if(s!=null){resetForm();refreshCombos();refreshSalesTable();}}
    public void searchByDate(){String d=searchDate.getText().trim();if(!validateSearchDate(view,d))return;refreshSalesTable();if(!displayedSales.isEmpty())salesTable.setRowSelectionInterval(0,0);}
    public void clearSearch(){clearSalesSearch();searchDate.setText("");refreshSalesTable();clearSelectedSaleDetails("Seleccione una venta para ver sus datos completos.");}
    public void invoiceSelected(){Sale s=selectedSale();generateInvoice(view,s,s==null?"Consumidor Final":customerName(s));}
    public void deleteSelected() {
        if (deleteSale(view, selectedSale())) {
            if (onSaleDeleted != null) onSaleDeleted.run();
            refreshSalesTable();
            clearSelectedSaleDetails("La venta fue eliminada.");
        }
    }
    public List<CartLine> getCart() { return List.copyOf(cart); }
    public double getDiscountPercentage() { return discountPercentage; }
    public String getActiveSalesDate() { return activeSalesDate; }

    public List<SaleItem> getCartItems() {
        List<SaleItem> items = new ArrayList<>();
        for (CartLine line : cart) {
            Product product = store.findProduct(line.productCode());
            if (product != null) items.add(new SaleItem(product.getProductCode(), product.getName(), line.quantity(),
                    product.getPurchaseCost(), product.getSellingPrice()));
        }
        return items;
    }

    public CartSummary getCartSummary() {
        double subtotal = 0.0;
        double purchaseCost = 0.0;
        for (SaleItem item : getCartItems()) {
            subtotal += item.calculateSubtotal();
            purchaseCost += item.calculatePurchaseCost();
        }
        double roundedSubtotal = Validation.roundMoney(subtotal);
        double discount = Validation.roundMoney(roundedSubtotal * discountPercentage / 100.0);
        double total = Validation.roundMoney(roundedSubtotal - discount);
        double profit = Validation.roundMoney(total - purchaseCost);
        double margin = total > 0 ? Validation.roundMoney(profit / total * 100.0) : 0.0;
        return new CartSummary(roundedSubtotal, discount, total, profit, margin);
    }

    public boolean addProduct(Component parent, String code, String quantityText) {
        if (code == null) { ViewDialogs.warn(parent, "Seleccione un producto disponible."); return false; }
        try {
            int quantity = Integer.parseInt(quantityText.trim());
            if (quantity <= 0) { ViewDialogs.warn(parent, "La cantidad debe ser mayor que cero."); return false; }
            Product product = store.findProduct(code);
            if (product == null) { ViewDialogs.warn(parent, "El producto no existe."); return false; }
            int inCart = cart.stream().filter(line -> line.productCode().equalsIgnoreCase(code)).mapToInt(CartLine::quantity).sum();
            if (inCart + quantity > product.getStock()) {
                ViewDialogs.warn(parent, "Stock insuficiente para " + product.getName() + ". Disponible: " + product.getStock() + ".");
                return false;
            }
            cart.add(new CartLine(product.getProductCode(), quantity));
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "Ingrese una cantidad entera válida.");
            return false;
        }
    }

    public boolean removeProduct(Component parent, int row) {
        if (row < 0 || row >= cart.size()) { ViewDialogs.warn(parent, "Seleccione una línea del carrito para quitar."); return false; }
        cart.remove(row);
        return true;
    }

    public boolean applyDiscount(Component parent, String percentageText) {
        try {
            double percentage = Double.parseDouble(percentageText.trim());
            if (!Validation.isFinite(percentage) || percentage < 0 || percentage >= 100) {
                ViewDialogs.warn(parent, "El descuento debe estar entre 0% y menos de 100%.");
                return false;
            }
            discountPercentage = percentage;
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "Ingrese un porcentaje de descuento numérico válido.");
            return false;
        }
    }

    public String verifyAge(Component parent, String date, String birthDate) {
        try {
            if (!Validation.isValidDate(date)) throw new IllegalArgumentException("Ingrese una fecha de venta válida (YYYY-MM-DD).");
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

    public Sale completeSale(Component parent, String date, String seller, String paymentType, Integer customerId) {
        if (cart.isEmpty()) { ViewDialogs.warn(parent, "Agregue al menos un producto al detalle de venta."); return null; }
        try {
            Sale draft = store.createDraftSale(date, seller, paymentType, customerId);
            for (CartLine line : cart) store.addProductToSale(draft, line.productCode(), line.quantity());
            if (discountPercentage > 0) draft.applyDiscount(discountPercentage);
            if (verifiedBirthDate != null) draft.confirmAge(verifiedBirthDate);
            else throw new BusinessRuleException("Debe verificar que el cliente tenga al menos 18 años antes de completar la venta.");
            if (!ViewDialogs.confirm(parent, "¿Completar venta por " + ViewDialogs.money(draft.calculateTotal()) + "?")) return null;
            store.completeSale(draft);
            String invoiceNotice = "";
            if (draft.calculateTotal() >= 50.0) {
                try {
                    var customer = draft.getCustomerId() > 0 ? store.findCustomer(draft.getCustomerId()) : null;
                    String name = customer == null ? "Consumidor Final" : customer.getName();
                    Path invoice = store.generateInvoice(draft, name);
                    invoiceNotice = "\nFactura PDF automática: " + invoice.toAbsolutePath();
                } catch (IOException | RuntimeException invoiceError) {
                    invoiceNotice = "\nLa venta quedó guardada, pero no se pudo generar su factura PDF: " + invoiceError.getMessage();
                }
            }
            ViewDialogs.info(parent, "Venta #" + draft.getSaleId() + " registrada. Total: " + ViewDialogs.money(draft.calculateTotal())
                    + " | Ganancia bruta: " + ViewDialogs.money(draft.calculateGrossProfit()) + invoiceNotice);
            cart.clear();
            discountPercentage = 0.0;
            verifiedBirthDate = null;
            return draft;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
        } catch (RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo guardar la venta en MongoDB. Verifique la conexión y vuelva a intentar.\n" + exception.getMessage());
        }
        return null;
    }

    public boolean validateSearchDate(Component parent, String date) {
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(parent, "Ingrese una fecha válida con formato YYYY-MM-DD.");
            return false;
        }
        activeSalesDate = date;
        return true;
    }

    public void clearSalesSearch() { activeSalesDate = ""; }

    public void generateInvoice(Component parent, Sale sale, String customerName) {
        if (sale == null) return;
        try {
            Path invoice = store.generateInvoice(sale, customerName);
            ViewDialogs.info(parent, "Factura PDF generada:\n" + invoice.toAbsolutePath());
        } catch (IOException | RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo generar la factura PDF: " + exception.getMessage());
        }
    }

    public boolean deleteSale(Component parent, Sale sale) {
        if (!services.isAdministrator()) {
            ViewDialogs.warn(parent, "Solo el administrador puede eliminar ventas.");
            return false;
        }
        if (sale == null) { ViewDialogs.warn(parent, "Seleccione una venta del historial."); return false; }
        String message = "¿Eliminar la venta #" + sale.getSaleId() + " por " + ViewDialogs.money(sale.getTotalAmount())
                + "?\nSe eliminará su factura de los registros y se devolverán las unidades al inventario.";
        if (!ViewDialogs.confirm(parent, message)) return false;
        try {
            store.deleteSale(sale.getSaleId());
            ViewDialogs.info(parent, "Venta eliminada y existencias restauradas.");
            return true;
        } catch (RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo eliminar la venta: " + exception.getMessage());
            return false;
        }
    }

    public void resetSale() { cart.clear(); discountPercentage = 0.0; verifiedBirthDate = null; }
}
