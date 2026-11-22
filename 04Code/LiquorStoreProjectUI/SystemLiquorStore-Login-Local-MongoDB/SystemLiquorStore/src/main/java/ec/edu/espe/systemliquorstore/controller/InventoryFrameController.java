package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.InventoryFrame;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import java.awt.Color;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public final class InventoryFrameController {
    private final InventoryFrame view; private final StoreController store; private final JComboBox<String> product;
    private final JTextField date, quantity; private final JLabel lowStatus; private final JTable lowTable, movementsTable;
    private final DefaultTableModel lowModel, movementsModel;
    public InventoryFrameController(ApplicationServices services, InventoryFrame view, JComboBox<String> product,
            JTextField date, JTextField quantity, JLabel lowStatus, JTable lowTable, JTable movementsTable) {
        this.view=view; this.store=new StoreController(services); this.product=product; this.date=date; this.quantity=quantity;
        this.lowStatus=lowStatus; this.lowTable=lowTable; this.movementsTable=movementsTable;
        lowModel=(DefaultTableModel)lowTable.getModel(); movementsModel=(DefaultTableModel)movementsTable.getModel();
    }
    public void initialize(){lowTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);lowTable.getTableHeader().setReorderingAllowed(false);movementsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);movementsTable.getTableHeader().setReorderingAllowed(false);date.setText(ViewDialogs.today());refresh();}
    private String selectedCode(){Object item=product.getSelectedItem();if(item==null)return null;String s=item.toString();int i=s.indexOf(" - ");return i>0?s.substring(0,i).trim():s.trim();}
    public void refresh(){String previous=selectedCode();product.removeAllItems();int selected=0;List<Product> products=store.getProducts();for(int i=0;i<products.size();i++){Product p=products.get(i);product.addItem(p.getProductCode()+" - "+p.getName()+" (Stock: "+p.getStock()+")");if(previous!=null&&p.getProductCode().equalsIgnoreCase(previous))selected=i;}if(!products.isEmpty())product.setSelectedIndex(selected);
        lowModel.setRowCount(0);List<Product> lows=store.getLowStockProducts();for(Product p:lows)lowModel.addRow(new Object[]{p.getProductCode(),p.getName(),p.getStock(),p.getMinimumStock()});if(lows.isEmpty()){lowStatus.setForeground(new Color(25,135,84));lowStatus.setText("Sin alertas: todos los productos superan su stock mínimo.");}else{lowStatus.setForeground(new Color(180,35,24));lowStatus.setText("Alerta: "+lows.size()+" producto(s) con stock bajo o igual al mínimo.");}
        movementsModel.setRowCount(0);for(StockMovement m:store.getMovements()){Product p=store.findProduct(m.getProductCode());movementsModel.addRow(new Object[]{m.getMovementId(),m.getDate(),m.getProductCode(),p==null?m.getProductCode():p.getName(),"ENTRY".equals(m.getMovementType())?"Entrada":"Salida",m.getQuantity()});}}
    public void registerEntry(){registerMovement(true);} public void registerExit(){registerMovement(false);}
    private void registerMovement(boolean entry){String code=selectedCode(),d=date.getText().trim();if(code==null){ViewDialogs.warn(view,"Seleccione un producto registrado.");return;}if(!Validation.isValidDate(d)){ViewDialogs.warn(view,"Ingrese una fecha válida (YYYY-MM-DD).");return;}try{int q=Integer.parseInt(quantity.getText().trim());String action=entry?"entrada":"salida";if(!ViewDialogs.confirm(view,"¿Registrar "+action+" de "+q+" unidades para "+code+"?"))return;Product p=entry?store.registerEntry(code,q,d):store.registerExit(code,q,d);ViewDialogs.info(view,"Movimiento registrado. Nuevo stock de "+p.getName()+": "+p.getStock());quantity.setText("");refresh();}catch(NumberFormatException e){ViewDialogs.warn(view,"La cantidad debe ser un número entero positivo.");}catch(IllegalArgumentException|BusinessRuleException e){ViewDialogs.warn(view,e.getMessage());}}
}
