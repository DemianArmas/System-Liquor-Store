package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class PurchaseOrderFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private final List<PurchaseOrderItem> draftItems = new ArrayList<>();
    private DefaultTableModel draftModel;
    private DefaultTableModel ordersModel;

    public PurchaseOrderFrame() {
        this(ApplicationServices.inMemory());
    }

    public PurchaseOrderFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTables();
        configureWindow();
        orderDateField.setText(ViewDialogs.today());
        receiveDateField.setText(ViewDialogs.today());
        refreshCombos();
        refreshDraftTable();
        refreshOrdersTable();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(registerOrderButton);
    }

    private void configureTables() {
        draftModel = (DefaultTableModel) draftItemsTable.getModel();
        draftItemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        draftItemsTable.getTableHeader().setReorderingAllowed(false);

        ordersModel = (DefaultTableModel) ordersTable.getModel();
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getTableHeader().setReorderingAllowed(false);
    }

    private void addDraftItem() {
        String code = getSelectedCode(productCombo);
        if (code == null) {
            ViewDialogs.warn(this, "Seleccione un producto.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            PurchaseOrderItem item = new PurchaseOrderItem(code, quantity);
            draftItems.add(item);
            quantityField.setText("");
            refreshDraftTable();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "La cantidad debe ser un número entero positivo.");
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void removeDraftItem() {
        int row = draftItemsTable.getSelectedRow();
        if (row < 0) {
            ViewDialogs.warn(this, "Seleccione un ítem del borrador para quitar.");
            return;
        }
        draftItems.remove(row);
        refreshDraftTable();
    }

    private void clearDraft() {
        draftItems.clear();
        quantityField.setText("");
        orderDateField.setText(ViewDialogs.today());
        refreshDraftTable();
    }

    private void registerOrder() {
        Integer supplierId = getSelectedId(supplierCombo);
        if (supplierId == null) {
            ViewDialogs.warn(this, "Seleccione un proveedor registrado.");
            return;
        }
        String date = orderDateField.getText().trim();
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(this, "Ingrese una fecha de pedido válida (YYYY-MM-DD).");
            return;
        }
        if (draftItems.isEmpty()) {
            ViewDialogs.warn(this, "Agregue al menos un producto al pedido.");
            return;
        }
        if (!ViewDialogs.confirm(this, "¿Registrar pedido con " + draftItems.size() + " línea(s)?")) {
            return;
        }
        try {
            PurchaseOrder created = services.purchaseOrders().registerOrder(supplierId, date, new ArrayList<>(draftItems));
            clearDraft();
            refreshOrdersTable();
            ViewDialogs.info(this, "Pedido #" + created.getOrderId() + " registrado en estado PENDIENTE.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void receiveSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            ViewDialogs.warn(this, "Seleccione un pedido de la tabla inferior.");
            return;
        }
        int orderId = Integer.parseInt(String.valueOf(ordersModel.getValueAt(row, 0)));
        String receiveDate = receiveDateField.getText().trim();
        if (!Validation.isValidDate(receiveDate)) {
            ViewDialogs.warn(this, "Ingrese una fecha de recepción válida (YYYY-MM-DD).");
            return;
        }
        if (!ViewDialogs.confirm(this, "¿Confirmar recepción del pedido #" + orderId + " e ingresar stock?")) {
            return;
        }
        try {
            services.purchaseOrders().receiveOrder(orderId, receiveDate);
            refreshOrdersTable();
            ViewDialogs.info(this, "Pedido #" + orderId + " recibido e inventario actualizado.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private Integer getSelectedId(javax.swing.JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String text = item.toString();
        int idx = text.indexOf(" - ");
        if (idx <= 0) {
            return null;
        }
        return Integer.parseInt(text.substring(0, idx).trim());
    }

    private String getSelectedCode(javax.swing.JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String text = item.toString();
        int idx = text.indexOf(" - ");
        return idx > 0 ? text.substring(0, idx).trim() : text.trim();
    }

    private void refreshCombos() {
        supplierCombo.removeAllItems();
        for (Supplier s : services.store().getSuppliers()) {
            supplierCombo.addItem(s.getSupplierId() + " - " + s.getName());
        }
        productCombo.removeAllItems();
        for (Product p : services.store().getProducts()) {
            productCombo.addItem(p.getProductCode() + " - " + p.getName() + " (Costo: "
                    + String.format(Locale.US, "%.2f", p.getPurchaseCost()) + ")");
        }
    }

    private void refreshDraftTable() {
        draftModel.setRowCount(0);
        double totalEstimated = 0.0;
        for (PurchaseOrderItem item : draftItems) {
            Product product = services.store().findProduct(item.getProductCode());
            String name = product != null ? product.getName() : item.getProductCode();
            double unitCost = product != null ? product.getPurchaseCost() : 0.0;
            double subtotal = unitCost * item.getQuantity();
            totalEstimated += subtotal;
            draftModel.addRow(new Object[]{
                item.getProductCode(),
                name,
                item.getQuantity(),
                String.format(Locale.US, "%.2f", unitCost),
                String.format(Locale.US, "%.2f", subtotal)
            });
        }
        draftTotalLabel.setText("Total estimado del pedido: " + ViewDialogs.money(totalEstimated));
    }

    private void refreshOrdersTable() {
        ordersModel.setRowCount(0);
        for (PurchaseOrder order : services.purchaseOrders().getOrders()) {
            Supplier supplier = services.store().findSupplier(order.getSupplierId());
            String supplierName = supplier != null ? supplier.getName() : String.valueOf(order.getSupplierId());
            ordersModel.addRow(new Object[]{
                order.getOrderId(),
                order.getOrderDate(),
                supplierName,
                order.getItems().size(),
                String.format(Locale.US, "%.2f", calculateOrderTotal(order)),
                order.isPending() ? "PENDIENTE" : "RECIBIDO"
            });
        }
    }

    private double calculateOrderTotal(PurchaseOrder order) {
        double total = 0.0;
        for (PurchaseOrderItem item : order.getItems()) {
            Product product = services.store().findProduct(item.getProductCode());
            if (product != null) {
                total += product.getPurchaseCost() * item.getQuantity();
            }
        }
        return total;
    }

    private void returnToMainMenu() {
        new MainMenuFrame(services).setVisible(true);
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        headerLabel = new javax.swing.JLabel();
        createPanel = new javax.swing.JPanel();
        supplierLabel = new javax.swing.JLabel();
        supplierCombo = new javax.swing.JComboBox<>();
        orderDateLabel = new javax.swing.JLabel();
        orderDateField = new javax.swing.JTextField();
        productLabel = new javax.swing.JLabel();
        productCombo = new javax.swing.JComboBox<>();
        quantityLabel = new javax.swing.JLabel();
        quantityField = new javax.swing.JTextField();
        addItemButton = new javax.swing.JButton();
        removeItemButton = new javax.swing.JButton();
        draftScrollPane = new javax.swing.JScrollPane();
        draftItemsTable = new javax.swing.JTable();
        draftTotalLabel = new javax.swing.JLabel();
        registerOrderButton = new javax.swing.JButton();
        clearDraftButton = new javax.swing.JButton();
        ordersPanel = new javax.swing.JPanel();
        ordersScrollPane = new javax.swing.JScrollPane();
        ordersTable = new javax.swing.JTable();
        receiveDateLabel = new javax.swing.JLabel();
        receiveDateField = new javax.swing.JTextField();
        receiveOrderButton = new javax.swing.JButton();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Pedidos a Proveedores");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Pedidos a Proveedores y Recepción (US-003)");

        createPanel.setBackground(new java.awt.Color(255, 255, 255));
        createPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Nuevo Pedido a Proveedor"));

        supplierLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        supplierLabel.setText("Proveedor:");

        supplierCombo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        orderDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        orderDateLabel.setText("Fecha Pedido:");

        orderDateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        productLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        productLabel.setText("Producto:");

        productCombo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        quantityLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        quantityLabel.setText("Cantidad:");

        quantityField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        addItemButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        addItemButton.setText("Agregar Ítem");
        addItemButton.setFocusPainted(false);
        addItemButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addItemButtonActionPerformed(evt);
            }
        });

        removeItemButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        removeItemButton.setText("Quitar Ítem");
        removeItemButton.setFocusPainted(false);
        removeItemButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeItemButtonActionPerformed(evt);
            }
        });

        draftItemsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Cantidad", "Costo Unit. (USD)", "Subtotal (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        draftScrollPane.setViewportView(draftItemsTable);

        draftTotalLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        draftTotalLabel.setText("Total estimado del pedido: USD 0.00");

        registerOrderButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        registerOrderButton.setText("Registrar Pedido");
        registerOrderButton.setFocusPainted(false);
        registerOrderButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerOrderButtonActionPerformed(evt);
            }
        });

        clearDraftButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        clearDraftButton.setText("Limpiar Borrador");
        clearDraftButton.setFocusPainted(false);
        clearDraftButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearDraftButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout createPanelLayout = new javax.swing.GroupLayout(createPanel);
        createPanel.setLayout(createPanelLayout);
        createPanelLayout.setHorizontalGroup(
            createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(createPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(supplierLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(supplierCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(orderDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(orderDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(productLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(quantityLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(addItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(removeItemButton, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE))
                    .addComponent(draftScrollPane)
                    .addGroup(createPanelLayout.createSequentialGroup()
                        .addComponent(draftTotalLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(clearDraftButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(registerOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        createPanelLayout.setVerticalGroup(
            createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(createPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(supplierLabel)
                    .addComponent(supplierCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(orderDateLabel)
                    .addComponent(orderDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(productLabel)
                    .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(quantityLabel)
                    .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(removeItemButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(draftScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(createPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(draftTotalLabel)
                    .addComponent(clearDraftButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(registerOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        ordersPanel.setBackground(new java.awt.Color(255, 255, 255));
        ordersPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Pedidos Registrados y Recepción de Mercadería"));

        ordersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Pedido", "Fecha", "Proveedor", "Líneas", "Costo Total (USD)", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        ordersScrollPane.setViewportView(ordersTable);

        receiveDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        receiveDateLabel.setText("Fecha Recepción:");

        receiveDateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        receiveOrderButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        receiveOrderButton.setText("Recibir Pedido Seleccionado");
        receiveOrderButton.setFocusPainted(false);
        receiveOrderButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                receiveOrderButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout ordersPanelLayout = new javax.swing.GroupLayout(ordersPanel);
        ordersPanel.setLayout(ordersPanelLayout);
        ordersPanelLayout.setHorizontalGroup(
            ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ordersPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(ordersScrollPane)
                    .addGroup(ordersPanelLayout.createSequentialGroup()
                        .addComponent(receiveDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(receiveDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(receiveOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        ordersPanelLayout.setVerticalGroup(
            ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ordersPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(ordersScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(ordersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(receiveDateLabel)
                    .addComponent(receiveDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(receiveOrderButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        backButton.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        backButton.setText("Volver al Menú");
        backButton.setFocusPainted(false);
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(createPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ordersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(headerLabel)
                .addGap(10, 10, 10)
                .addComponent(createPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(ordersPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void addItemButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addItemButtonActionPerformed
        addDraftItem();
    }//GEN-LAST:event_addItemButtonActionPerformed

    private void removeItemButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeItemButtonActionPerformed
        removeDraftItem();
    }//GEN-LAST:event_removeItemButtonActionPerformed

    private void clearDraftButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearDraftButtonActionPerformed
        clearDraft();
    }//GEN-LAST:event_clearDraftButtonActionPerformed

    private void registerOrderButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerOrderButtonActionPerformed
        registerOrder();
    }//GEN-LAST:event_registerOrderButtonActionPerformed

    private void receiveOrderButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_receiveOrderButtonActionPerformed
        receiveSelectedOrder();
    }//GEN-LAST:event_receiveOrderButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PurchaseOrderFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addItemButton;
    private javax.swing.JButton backButton;
    private javax.swing.JButton clearDraftButton;
    private javax.swing.JPanel createPanel;
    private javax.swing.JTable draftItemsTable;
    private javax.swing.JScrollPane draftScrollPane;
    private javax.swing.JLabel draftTotalLabel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JTextField orderDateField;
    private javax.swing.JLabel orderDateLabel;
    private javax.swing.JPanel ordersPanel;
    private javax.swing.JScrollPane ordersScrollPane;
    private javax.swing.JTable ordersTable;
    private javax.swing.JComboBox<String> productCombo;
    private javax.swing.JLabel productLabel;
    private javax.swing.JTextField quantityField;
    private javax.swing.JLabel quantityLabel;
    private javax.swing.JTextField receiveDateField;
    private javax.swing.JLabel receiveDateLabel;
    private javax.swing.JButton receiveOrderButton;
    private javax.swing.JButton registerOrderButton;
    private javax.swing.JButton removeItemButton;
    private javax.swing.JComboBox<String> supplierCombo;
    private javax.swing.JLabel supplierLabel;
    // End of variables declaration//GEN-END:variables
}
