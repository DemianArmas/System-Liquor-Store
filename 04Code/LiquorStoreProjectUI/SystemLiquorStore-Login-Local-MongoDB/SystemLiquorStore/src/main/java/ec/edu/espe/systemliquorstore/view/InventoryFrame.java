package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Color;
import java.util.List;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class InventoryFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private DefaultTableModel lowStockModel;
    private DefaultTableModel movementsModel;

    public InventoryFrame() {
        this(ApplicationServices.inMemory());
    }

    public InventoryFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTables();
        configureWindow();
        dateField.setText(ViewDialogs.today());
        refreshAll();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(entryButton);
    }

    private void configureTables() {
        lowStockModel = (DefaultTableModel) lowStockTable.getModel();
        lowStockTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lowStockTable.getTableHeader().setReorderingAllowed(false);

        movementsModel = (DefaultTableModel) movementsTable.getModel();
        movementsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        movementsTable.getTableHeader().setReorderingAllowed(false);
    }

    private void registerMovement(boolean isEntry) {
        String productCode = getSelectedProductCode();
        if (productCode == null) {
            ViewDialogs.warn(this, "Seleccione un producto registrado.");
            return;
        }
        String date = dateField.getText().trim();
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(this, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            String actionLabel = isEntry ? "entrada" : "salida";
            if (!ViewDialogs.confirm(this, "¿Registrar " + actionLabel + " de " + quantity + " unidades para " + productCode + "?")) {
                return;
            }
            Product updated = isEntry
                    ? services.inventory().registerEntry(productCode, quantity, date)
                    : services.inventory().registerExit(productCode, quantity, date);
            quantityField.setText("");
            refreshAll();
            ViewDialogs.info(this, "Movimiento registrado. Nuevo stock de " + updated.getName() + ": " + updated.getStock());
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "La cantidad debe ser un número entero positivo.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private String getSelectedProductCode() {
        Object selected = productCombo.getSelectedItem();
        if (selected == null) {
            return null;
        }
        String text = selected.toString();
        int idx = text.indexOf(" - ");
        return idx > 0 ? text.substring(0, idx).trim() : text.trim();
    }

    private void refreshAll() {
        refreshProductCombo();
        refreshLowStockTable();
        refreshMovementsTable();
    }

    private void refreshProductCombo() {
        String previousCode = getSelectedProductCode();
        productCombo.removeAllItems();
        int restoreIndex = 0;
        List<Product> products = services.store().getProducts();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            productCombo.addItem(p.getProductCode() + " - " + p.getName() + " (Stock: " + p.getStock() + ")");
            if (previousCode != null && p.getProductCode().equalsIgnoreCase(previousCode)) {
                restoreIndex = i;
            }
        }
        if (!products.isEmpty()) {
            productCombo.setSelectedIndex(restoreIndex);
        }
    }

    private void refreshLowStockTable() {
        lowStockModel.setRowCount(0);
        List<Product> lowStockProducts = services.inventory().getLowStockProducts();
        for (Product product : lowStockProducts) {
            lowStockModel.addRow(new Object[]{
                product.getProductCode(),
                product.getName(),
                product.getStock(),
                product.getMinimumStock()
            });
        }
        if (lowStockProducts.isEmpty()) {
            lowStockStatusLabel.setForeground(new Color(25, 135, 84));
            lowStockStatusLabel.setText("Sin alertas: todos los productos superan su stock mínimo.");
        } else {
            lowStockStatusLabel.setForeground(new Color(180, 35, 24));
            lowStockStatusLabel.setText("Alerta US-002: " + lowStockProducts.size() + " producto(s) con stock bajo o igual al mínimo.");
        }
    }

    private void refreshMovementsTable() {
        movementsModel.setRowCount(0);
        for (StockMovement movement : services.inventory().getMovements()) {
            Product product = services.store().findProduct(movement.getProductCode());
            String productName = product != null ? product.getName() : movement.getProductCode();
            movementsModel.addRow(new Object[]{
                movement.getMovementId(),
                movement.getDate(),
                movement.getProductCode(),
                productName,
                "ENTRY".equals(movement.getMovementType()) ? "Entrada" : "Salida",
                movement.getQuantity()
            });
        }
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
        movementPanel = new javax.swing.JPanel();
        productLabel = new javax.swing.JLabel();
        productCombo = new javax.swing.JComboBox<>();
        quantityLabel = new javax.swing.JLabel();
        quantityField = new javax.swing.JTextField();
        dateLabel = new javax.swing.JLabel();
        dateField = new javax.swing.JTextField();
        entryButton = new javax.swing.JButton();
        exitButton = new javax.swing.JButton();
        lowStockPanel = new javax.swing.JPanel();
        lowStockStatusLabel = new javax.swing.JLabel();
        lowStockScrollPane = new javax.swing.JScrollPane();
        lowStockTable = new javax.swing.JTable();
        movementsPanel = new javax.swing.JPanel();
        movementsScrollPane = new javax.swing.JScrollPane();
        movementsTable = new javax.swing.JTable();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Inventario");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Control de Inventario y Alertas (US-001 / US-002)");

        movementPanel.setBackground(new java.awt.Color(255, 255, 255));
        movementPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Registrar Movimiento Manual de Stock"));

        productLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        productLabel.setText("Producto:");

        productCombo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        quantityLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        quantityLabel.setText("Cantidad:");

        quantityField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        dateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        dateLabel.setText("Fecha:");

        dateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        entryButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        entryButton.setText("Registrar Entrada");
        entryButton.setFocusPainted(false);
        entryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                entryButtonActionPerformed(evt);
            }
        });

        exitButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        exitButton.setText("Registrar Salida");
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout movementPanelLayout = new javax.swing.GroupLayout(movementPanel);
        movementPanel.setLayout(movementPanelLayout);
        movementPanelLayout.setHorizontalGroup(
            movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(productLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(quantityLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(dateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(entryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(exitButton, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );
        movementPanelLayout.setVerticalGroup(
            movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(productLabel)
                    .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(quantityLabel)
                    .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateLabel)
                    .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(entryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(exitButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lowStockPanel.setBackground(new java.awt.Color(255, 255, 255));
        lowStockPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Alertas de Stock Bajo (US-002)"));

        lowStockStatusLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lowStockStatusLabel.setText("Estado de inventario");

        lowStockTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Stock Actual", "Stock Mínimo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        lowStockScrollPane.setViewportView(lowStockTable);

        javax.swing.GroupLayout lowStockPanelLayout = new javax.swing.GroupLayout(lowStockPanel);
        lowStockPanel.setLayout(lowStockPanelLayout);
        lowStockPanelLayout.setHorizontalGroup(
            lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lowStockPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lowStockStatusLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lowStockScrollPane))
                .addGap(12, 12, 12))
        );
        lowStockPanelLayout.setVerticalGroup(
            lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lowStockPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lowStockStatusLabel)
                .addGap(8, 8, 8)
                .addComponent(lowStockScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        movementsPanel.setBackground(new java.awt.Color(255, 255, 255));
        movementsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Historial de Movimientos de Inventario"));

        movementsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Fecha", "Código", "Producto", "Tipo", "Cantidad"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        movementsScrollPane.setViewportView(movementsTable);

        javax.swing.GroupLayout movementsPanelLayout = new javax.swing.GroupLayout(movementsPanel);
        movementsPanel.setLayout(movementsPanelLayout);
        movementsPanelLayout.setHorizontalGroup(
            movementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementsPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(movementsScrollPane)
                .addGap(12, 12, 12))
        );
        movementsPanelLayout.setVerticalGroup(
            movementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementsPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(movementsScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(movementPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lowStockPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(movementsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(headerLabel)
                .addGap(12, 12, 12)
                .addComponent(movementPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lowStockPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(movementsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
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

    private void entryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_entryButtonActionPerformed
        registerMovement(true);
    }//GEN-LAST:event_entryButtonActionPerformed

    private void exitButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitButtonActionPerformed
        registerMovement(false);
    }//GEN-LAST:event_exitButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JTextField dateField;
    private javax.swing.JLabel dateLabel;
    private javax.swing.JButton entryButton;
    private javax.swing.JButton exitButton;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel lowStockPanel;
    private javax.swing.JScrollPane lowStockScrollPane;
    private javax.swing.JLabel lowStockStatusLabel;
    private javax.swing.JTable lowStockTable;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel movementPanel;
    private javax.swing.JPanel movementsPanel;
    private javax.swing.JScrollPane movementsScrollPane;
    private javax.swing.JTable movementsTable;
    private javax.swing.JComboBox<String> productCombo;
    private javax.swing.JLabel productLabel;
    private javax.swing.JTextField quantityField;
    private javax.swing.JLabel quantityLabel;
    // End of variables declaration//GEN-END:variables
}
