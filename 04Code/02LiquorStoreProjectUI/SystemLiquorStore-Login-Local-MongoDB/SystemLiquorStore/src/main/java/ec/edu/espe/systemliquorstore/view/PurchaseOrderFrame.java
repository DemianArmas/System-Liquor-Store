package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.PurchaseOrderFrameController;
import ec.edu.espe.systemliquorstore.port.PurchaseOrderView;
import ec.edu.espe.systemliquorstore.ui.CalendarInput;
import ec.edu.espe.systemliquorstore.ui.ComboSelection;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.RecordActions;
import ec.edu.espe.systemliquorstore.ui.TableSorting;
import java.time.LocalDate;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class PurchaseOrderFrame extends javax.swing.JFrame implements PurchaseOrderView {

    private final PurchaseOrderFrameController controller;

    public PurchaseOrderFrame() {
        this(new PurchaseOrderFrameController());
    }

    public PurchaseOrderFrame(PurchaseOrderFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        TableSorting.singleSelection(tblDraftItems);
        TableSorting.singleSelection(tblOrders);
        RecordActions.addBar(this, RecordActions.button("View items", controller::showItems),
                RecordActions.button("Edit pending order", controller::editOrder),
                RecordActions.button("Delete pending order", controller::deleteOrder));
        controller.initialize(this);
    }

    public String orderDate() {
        return txtOrderDate.getText();
    }

    public String receiveDate() {
        return txtReceiveDate.getText();
    }

    public String quantity() {
        return txtQuantity.getText();
    }

    public void setOrderDate(String date) {
        txtOrderDate.setText(date);
    }

    public void setReceiveDate(String date) {
        txtReceiveDate.setText(date);
    }

    public void clearQuantity() {
        txtQuantity.setText("");
    }

    public String selectedProductCode() {
        return ComboSelection.code(cmbProduct);
    }

    public Integer selectedSupplierId() {
        return ComboSelection.id(cmbSupplier);
    }

    public int selectedDraftRow() {
        return TableSorting.selectedModelRow(tblDraftItems);
    }

    public Integer selectedOrderId() {
        return (Integer) TableSorting.selectedValue(tblOrders, 0);
    }

    public void addSupplier(String label) {
        cmbSupplier.addItem(label);
    }

    public void addProduct(String label) {
        cmbProduct.addItem(label);
    }

    public void clearOptions() {
        cmbSupplier.removeAllItems();
        cmbProduct.removeAllItems();
    }

    public void clearDraftRows() {
        ((DefaultTableModel) tblDraftItems.getModel()).setRowCount(0);
    }

    public void addDraftRow(String code, String product, int quantity, String cost, String subtotal) {
        ((DefaultTableModel) tblDraftItems.getModel()).addRow(new Object[]{code, product, quantity, cost, subtotal});
    }

    public void showDraftTotal(String total) {
        lblDraftTotal.setText("Estimated order total: " + total);
    }

    public void clearOrders() {
        ((DefaultTableModel) tblOrders.getModel()).setRowCount(0);
    }

    public void addOrderRow(int id, LocalDate orderDate, String supplier, int lines, String total,
            String status, LocalDate receivedDate) {
        ((DefaultTableModel) tblOrders.getModel()).addRow(new Object[]{
                id, orderDate, supplier, lines, total, status, receivedDate});
    }

    private void configureWindow() {
        CalendarInput.install(txtOrderDate);
        CalendarInput.install(txtReceiveDate);
        InputHints.install(txtQuantity, "e.g. 6", "Enter the quantity to order.");
        TableSorting.install(tblDraftItems, 2, 3, 4);
        TableSorting.install(tblOrders, 0, 3, 4);
        InputHints.describe(btnAddItemButton, "Add this product and quantity to the draft.");
        InputHints.describe(btnRemoveItemButton, "Remove the selected draft line.");
        InputHints.describe(btnRegisterOrderButton, "Save this purchase order.");
        InputHints.describe(btnClearDraftButton, "Clear the draft.");
        InputHints.describe(btnReceiveOrderButton, "Receive this order and update stock.");
        InputHints.describe(btnBackButton, "Return to the main menu.");
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnRegisterOrderButton);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlCreate = new javax.swing.JPanel();
        lblSupplier = new javax.swing.JLabel();
        cmbSupplier = new javax.swing.JComboBox<>();
        lblOrderDate = new javax.swing.JLabel();
        txtOrderDate = new javax.swing.JTextField();
        lblProduct = new javax.swing.JLabel();
        cmbProduct = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        btnAddItemButton = new javax.swing.JButton();
        btnRemoveItemButton = new javax.swing.JButton();
        scrDraft = new javax.swing.JScrollPane();
        tblDraftItems = new javax.swing.JTable();
        lblDraftTotal = new javax.swing.JLabel();
        btnRegisterOrderButton = new javax.swing.JButton();
        btnClearDraftButton = new javax.swing.JButton();
        pnlOrders = new javax.swing.JPanel();
        scrOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        lblReceiveDate = new javax.swing.JLabel();
        txtReceiveDate = new javax.swing.JTextField();
        btnReceiveOrderButton = new javax.swing.JButton();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Purchase orders");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Purchase orders and receiving");

        pnlCreate.setBackground(new java.awt.Color(255, 255, 255));
        pnlCreate.setBorder(javax.swing.BorderFactory.createTitledBorder("New purchase order"));

        lblSupplier.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSupplier.setText("Supplier:");

        cmbSupplier.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblOrderDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblOrderDate.setText("Order date:");

        txtOrderDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblProduct.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblProduct.setText("Product:");

        cmbProduct.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblQuantity.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblQuantity.setText("Quantity:");

        txtQuantity.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnAddItemButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnAddItemButton.setText("Add item");
        btnAddItemButton.setFocusPainted(false);
        btnAddItemButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addItemButtonActionPerformed(evt);
            }
        });

        btnRemoveItemButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnRemoveItemButton.setText("Remove item");
        btnRemoveItemButton.setFocusPainted(false);
        btnRemoveItemButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeItemButtonActionPerformed(evt);
            }
        });

        tblDraftItems.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Code", "Product", "Quantity", "Unit cost (USD)", "Subtotal (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrDraft.setViewportView(tblDraftItems);

        lblDraftTotal.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblDraftTotal.setText("Estimated order total: USD 0.00");

        btnRegisterOrderButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRegisterOrderButton.setText("Register order");
        btnRegisterOrderButton.setFocusPainted(false);
        btnRegisterOrderButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerOrderButtonActionPerformed(evt);
            }
        });

        btnClearDraftButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnClearDraftButton.setText("Clear draft");
        btnClearDraftButton.setFocusPainted(false);
        btnClearDraftButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearDraftButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout createPanelLayout = new javax.swing.GroupLayout(pnlCreate);
        pnlCreate.setLayout(createPanelLayout);
        createPanelLayout.setHorizontalGroup(
            createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(createPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(lblSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(lblOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(lblProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(lblQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnAddItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnRemoveItemButton, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE))
                    .addComponent(scrDraft)
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(lblDraftTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnClearDraftButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnRegisterOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        createPanelLayout.setVerticalGroup(
            createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(createPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSupplier)
                    .addComponent(cmbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOrderDate)
                    .addComponent(txtOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProduct)
                    .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRemoveItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(scrDraft, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDraftTotal)
                    .addComponent(btnClearDraftButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegisterOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlOrders.setBackground(new java.awt.Color(255, 255, 255));
        pnlOrders.setBorder(javax.swing.BorderFactory.createTitledBorder("Orders and receiving"));

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order ID", "Order date", "Supplier", "Lines", "Total cost (USD)", "Status", "Received date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrOrders.setViewportView(tblOrders);

        lblReceiveDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblReceiveDate.setText("Received date:");

        txtReceiveDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnReceiveOrderButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnReceiveOrderButton.setText("Receive selected order");
        btnReceiveOrderButton.setFocusPainted(false);
        btnReceiveOrderButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                receiveOrderButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout ordersPanelLayout = new javax.swing.GroupLayout(pnlOrders);
        pnlOrders.setLayout(ordersPanelLayout);
        ordersPanelLayout.setHorizontalGroup(
            ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ordersPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrOrders)
                    .addGroup(ordersPanelLayout.createSequentialGroup()
                        .addComponent(lblReceiveDate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtReceiveDate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btnReceiveOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        ordersPanelLayout.setVerticalGroup(
            ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ordersPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(scrOrders, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblReceiveDate)
                    .addComponent(txtReceiveDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReceiveOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnBackButton.setText("Back to menu");
        btnBackButton.setFocusPainted(false);
        btnBackButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCreate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblHeader)
                .addGap(10, 10, 10)
                .addComponent(pnlCreate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlOrders, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void addItemButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addItemButtonActionPerformed
        controller.addItem();
    }//GEN-LAST:event_addItemButtonActionPerformed

    private void removeItemButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeItemButtonActionPerformed
        controller.removeItem();
    }//GEN-LAST:event_removeItemButtonActionPerformed

    private void clearDraftButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearDraftButtonActionPerformed
        controller.clearDraftForm();
    }//GEN-LAST:event_clearDraftButtonActionPerformed

    private void registerOrderButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerOrderButtonActionPerformed
        controller.registerOrderForm();
    }//GEN-LAST:event_registerOrderButtonActionPerformed

    private void receiveOrderButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_receiveOrderButtonActionPerformed
        controller.receiveOrderForm();
    }//GEN-LAST:event_receiveOrderButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        controller.returnToMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnAddItemButton;
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnClearDraftButton;
    private javax.swing.JPanel pnlCreate;
    private javax.swing.JTable tblDraftItems;
    private javax.swing.JScrollPane scrDraft;
    private javax.swing.JLabel lblDraftTotal;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JTextField txtOrderDate;
    private javax.swing.JLabel lblOrderDate;
    private javax.swing.JPanel pnlOrders;
    private javax.swing.JScrollPane scrOrders;
    private javax.swing.JTable tblOrders;
    private javax.swing.JComboBox<String> cmbProduct;
    private javax.swing.JLabel lblProduct;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JTextField txtReceiveDate;
    private javax.swing.JLabel lblReceiveDate;
    private javax.swing.JButton btnReceiveOrderButton;
    private javax.swing.JButton btnRegisterOrderButton;
    private javax.swing.JButton btnRemoveItemButton;
    private javax.swing.JComboBox<String> cmbSupplier;
    private javax.swing.JLabel lblSupplier;
    //GEN-END:variables

    public void editOrder(String supplier, String date, String buttonText) {
        cmbSupplier.setSelectedItem(supplier);
        setOrderDate(date);
        btnRegisterOrderButton.setText(buttonText);
        btnClearDraftButton.setText("Cancel edit");
        btnReceiveOrderButton.setEnabled(false);
    }

    public void endEdit() {
        btnRegisterOrderButton.setText("Register order");
        btnClearDraftButton.setText("Clear draft");
        btnReceiveOrderButton.setEnabled(true);
    }

    public void showItems(String title, List<Object[]> rows) {
        RecordActions.showTable(this, title, rows, "Code", "Product", "Quantity");
    }
}
