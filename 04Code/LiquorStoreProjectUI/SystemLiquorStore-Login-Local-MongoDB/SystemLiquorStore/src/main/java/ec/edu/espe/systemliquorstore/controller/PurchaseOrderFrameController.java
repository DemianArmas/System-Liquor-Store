package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.PurchaseOrderFrame;
import ec.edu.espe.systemliquorstore.view.TableSorting;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Handles purchase order actions and owns the temporary draft. */
public final class PurchaseOrderFrameController {
    private final StoreController store;
    private final List<PurchaseOrderItem> draftItems = new ArrayList<>();
    private PurchaseOrderFrame view; private JComboBox<String> supplierCombo, productCombo;
    private JTextField quantity, orderDate, receiveDate; private JTable draftTable, ordersTable;
    private JLabel totalLabel; private DefaultTableModel draftModel, ordersModel;

    public PurchaseOrderFrameController(ApplicationServices services) { store = new StoreController(services); }

    public void bind(PurchaseOrderFrame view, JComboBox<String> supplierCombo, JComboBox<String> productCombo,
            JTextField quantity, JTextField orderDate, JTextField receiveDate, JTable draftTable, JTable ordersTable, JLabel totalLabel) {
        this.view=view;this.supplierCombo=supplierCombo;this.productCombo=productCombo;this.quantity=quantity;this.orderDate=orderDate;this.receiveDate=receiveDate;this.draftTable=draftTable;this.ordersTable=ordersTable;this.totalLabel=totalLabel;
        draftModel=(DefaultTableModel)draftTable.getModel();ordersModel=(DefaultTableModel)ordersTable.getModel();
    }
    public void initialize(){draftTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);draftTable.getTableHeader().setReorderingAllowed(false);ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);ordersTable.getTableHeader().setReorderingAllowed(false);orderDate.setText(ViewDialogs.today());receiveDate.setText(ViewDialogs.today());refreshCombos();refreshDraftTable();refreshOrdersTable();}
    private Integer selectedId(JComboBox<String> c){Object x=c.getSelectedItem();if(x==null)return null;String s=x.toString();int i=s.indexOf(" - ");return i<1?null:Integer.valueOf(s.substring(0,i).trim());}
    private String selectedCode(JComboBox<String> c){Object x=c.getSelectedItem();if(x==null)return null;String s=x.toString();int i=s.indexOf(" - ");return i>0?s.substring(0,i).trim():s.trim();}
    private void refreshCombos(){supplierCombo.removeAllItems();for(var s:store.getSuppliers())supplierCombo.addItem(s.getSupplierId()+" - "+s.getName());productCombo.removeAllItems();for(Product p:store.getProducts())productCombo.addItem(p.getProductCode()+" - "+p.getName()+" (Costo: "+String.format(Locale.US,"%.2f",p.getPurchaseCost())+")");}
    private void refreshDraftTable(){draftModel.setRowCount(0);for(PurchaseOrderItem item:draftItems){Product p=store.findProduct(item.getProductCode());String n=p==null?item.getProductCode():p.getName();double cost=p==null?0:p.getPurchaseCost();draftModel.addRow(new Object[]{item.getProductCode(),n,item.getQuantity(),String.format(Locale.US,"%.2f",cost),String.format(Locale.US,"%.2f",cost*item.getQuantity())});}totalLabel.setText("Total estimado del pedido: "+ViewDialogs.money(calculateDraftTotal()));}
    private void refreshOrdersTable(){ordersModel.setRowCount(0);for(PurchaseOrder o:store.getOrders()){var s=store.findSupplier(o.getSupplierId());ordersModel.addRow(new Object[]{o.getOrderId(),o.getOrderDate(),s==null?String.valueOf(o.getSupplierId()):s.getName(),o.getItems().size(),String.format(Locale.US,"%.2f",calculateOrderTotal(o)),o.isPending()?"PENDIENTE":"RECIBIDO"});}}
    public void addItem(){if(addDraftItem(view,selectedCode(productCombo),quantity.getText())){quantity.setText("");refreshDraftTable();}}
    public void removeItem() {
        if (removeDraftItem(view, TableSorting.selectedModelRow(draftTable))) refreshDraftTable();
    }
    public void clearDraftForm(){clearDraft();quantity.setText("");orderDate.setText(ViewDialogs.today());refreshDraftTable();}
    public void registerOrderForm(){if(registerOrder(view,selectedId(supplierCombo),orderDate.getText().trim())){quantity.setText("");orderDate.setText(ViewDialogs.today());refreshDraftTable();refreshOrdersTable();}}
    public void receiveOrderForm() {
        int row = TableSorting.selectedModelRow(ordersTable);
        Integer id = row < 0 ? null : Integer.valueOf(String.valueOf(ordersModel.getValueAt(row, 0)));
        if (receiveOrder(view, id, receiveDate.getText().trim())) refreshOrdersTable();
    }

    public List<PurchaseOrderItem> getDraftItems() { return List.copyOf(draftItems); }

    public double calculateDraftTotal() {
        double total = 0.0;
        for (PurchaseOrderItem item : draftItems) {
            Product product = store.findProduct(item.getProductCode());
            if (product != null) total += product.getPurchaseCost() * item.getQuantity();
        }
        return total;
    }

    public double calculateOrderTotal(PurchaseOrder order) {
        double total = 0.0;
        for (PurchaseOrderItem item : order.getItems()) {
            Product product = store.findProduct(item.getProductCode());
            if (product != null) total += product.getPurchaseCost() * item.getQuantity();
        }
        return total;
    }

    public boolean addDraftItem(Component parent, String code, String quantityText) {
        if (code == null) { ViewDialogs.warn(parent, "Seleccione un producto."); return false; }
        try {
            draftItems.add(new PurchaseOrderItem(code, Integer.parseInt(quantityText.trim())));
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "La cantidad debe ser un número entero positivo.");
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
        }
        return false;
    }

    public boolean removeDraftItem(Component parent, int row) {
        if (row < 0 || row >= draftItems.size()) { ViewDialogs.warn(parent, "Seleccione un ítem del borrador para quitar."); return false; }
        draftItems.remove(row);
        return true;
    }

    public void clearDraft() { draftItems.clear(); }

    public boolean registerOrder(Component parent, Integer supplierId, String date) {
        if (supplierId == null) { ViewDialogs.warn(parent, "Seleccione un proveedor registrado."); return false; }
        if (!Validation.isValidDate(date)) { ViewDialogs.warn(parent, "Ingrese una fecha de pedido válida (YYYY-MM-DD)."); return false; }
        if (draftItems.isEmpty()) { ViewDialogs.warn(parent, "Agregue al menos un producto al pedido."); return false; }
        if (!ViewDialogs.confirm(parent, "¿Registrar pedido con " + draftItems.size() + " línea(s)?")) return false;
        try {
            PurchaseOrder created = store.registerOrder(supplierId, date, new ArrayList<>(draftItems));
            draftItems.clear();
            ViewDialogs.info(parent, "Pedido #" + created.getOrderId() + " registrado en estado PENDIENTE.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean receiveOrder(Component parent, Integer orderId, String date) {
        if (orderId == null) { ViewDialogs.warn(parent, "Seleccione un pedido de la tabla inferior."); return false; }
        if (!Validation.isValidDate(date)) { ViewDialogs.warn(parent, "Ingrese una fecha de recepción válida (YYYY-MM-DD)."); return false; }
        if (!ViewDialogs.confirm(parent, "¿Confirmar recepción del pedido #" + orderId + " e ingresar stock?")) return false;
        try {
            store.receiveOrder(orderId, date);
            ViewDialogs.info(parent, "Pedido #" + orderId + " recibido e inventario actualizado.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }
}
