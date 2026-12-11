package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.controller.InventoryFrameController;
import javax.swing.SwingUtilities;

public class InventoryFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private InventoryFrameController actionController;

    public InventoryFrame() {
        this(ApplicationServices.inMemory());
    }

    public InventoryFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        actionController = new InventoryFrameController(services, this, cmbProduct, txtDate, txtQuantity,
                lblLowStockStatus, tblLowStock, tblMovements);
        actionController.initialize();
    }

    public void focusLowStock() {
        SwingUtilities.invokeLater(tblLowStock::requestFocusInWindow);
    }

    public void focusMovements() {
        SwingUtilities.invokeLater(tblMovements::requestFocusInWindow);
    }

    private void configureWindow() {
        CalendarInput.install(txtDate);
        InputHints.install(txtQuantity, "Ej. 6", "Ingresa el número de unidades del movimiento. Ejemplo 6.");
        TableSorting.install(tblLowStock, 2, 3);
        TableSorting.install(tblMovements, 0, 5);
        InputHints.describe(btnEntryButton, "Suma al stock las unidades indicadas.");
        InputHints.describe(btnExitButton, "Resta del stock las unidades indicadas.");
        InputHints.describe(btnBackButton, "Regresa al menú principal.");
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnEntryButton);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlMovement = new javax.swing.JPanel();
        lblProduct = new javax.swing.JLabel();
        cmbProduct = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        btnEntryButton = new javax.swing.JButton();
        btnExitButton = new javax.swing.JButton();
        pnlLowStock = new javax.swing.JPanel();
        lblLowStockStatus = new javax.swing.JLabel();
        scrLowStock = new javax.swing.JScrollPane();
        tblLowStock = new javax.swing.JTable();
        pnlMovements = new javax.swing.JPanel();
        scrMovements = new javax.swing.JScrollPane();
        tblMovements = new javax.swing.JTable();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Inventario");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Control de Inventario y Alertas");

        pnlMovement.setBackground(new java.awt.Color(255, 255, 255));
        pnlMovement.setBorder(javax.swing.BorderFactory.createTitledBorder("Registrar Movimiento Manual de Stock"));

        lblProduct.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProduct.setText("Producto:");

        cmbProduct.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblQuantity.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblQuantity.setText("Cantidad:");

        txtQuantity.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDate.setText("Fecha:");

        txtDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnEntryButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEntryButton.setText("Registrar Entrada");
        btnEntryButton.setFocusPainted(false);
        btnEntryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                entryButtonActionPerformed(evt);
            }
        });

        btnExitButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        btnExitButton.setText("Registrar Salida");
        btnExitButton.setFocusPainted(false);
        btnExitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout movementPanelLayout = new javax.swing.GroupLayout(pnlMovement);
        pnlMovement.setLayout(movementPanelLayout);
        movementPanelLayout.setHorizontalGroup(
            movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnEntryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnExitButton, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );
        movementPanelLayout.setVerticalGroup(
            movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(movementPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProduct)
                    .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDate)
                    .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEntryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExitButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlLowStock.setBackground(new java.awt.Color(255, 255, 255));
        pnlLowStock.setBorder(javax.swing.BorderFactory.createTitledBorder("Alertas de Stock Bajo"));

        lblLowStockStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLowStockStatus.setText("Estado de inventario");

        tblLowStock.setModel(new javax.swing.table.DefaultTableModel(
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
        scrLowStock.setViewportView(tblLowStock);

        javax.swing.GroupLayout lowStockPanelLayout = new javax.swing.GroupLayout(pnlLowStock);
        pnlLowStock.setLayout(lowStockPanelLayout);
        lowStockPanelLayout.setHorizontalGroup(
            lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lowStockPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLowStockStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrLowStock))
                .addGap(12, 12, 12))
        );
        lowStockPanelLayout.setVerticalGroup(
            lowStockPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lowStockPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblLowStockStatus)
                .addGap(8, 8, 8)
                .addComponent(scrLowStock, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlMovements.setBackground(new java.awt.Color(255, 255, 255));
        pnlMovements.setBorder(javax.swing.BorderFactory.createTitledBorder("Historial de Movimientos de Inventario"));

        tblMovements.setModel(new javax.swing.table.DefaultTableModel(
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
        scrMovements.setViewportView(tblMovements);

        javax.swing.GroupLayout movementsPanelLayout = new javax.swing.GroupLayout(pnlMovements);
        pnlMovements.setLayout(movementsPanelLayout);
        movementsPanelLayout.setHorizontalGroup(
            movementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementsPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(scrMovements)
                .addGap(12, 12, 12))
        );
        movementsPanelLayout.setVerticalGroup(
            movementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(movementsPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(scrMovements, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnBackButton.setText("Volver al Menú");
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
                    .addComponent(pnlMovement, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlLowStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlMovements, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblHeader)
                .addGap(12, 12, 12)
                .addComponent(pnlMovement, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlLowStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlMovements, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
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
    }// </editor-fold>//GEN-END:initComponents

    private void entryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_entryButtonActionPerformed
        actionController.registerEntry();
    }//GEN-LAST:event_entryButtonActionPerformed

    private void exitButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitButtonActionPerformed
        actionController.registerExit();
    }//GEN-LAST:event_exitButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        new ec.edu.espe.systemliquorstore.controller.MainMenuController(services).returnToMenu(this);
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBackButton;
    private javax.swing.JTextField txtDate;
    private javax.swing.JLabel lblDate;
    private javax.swing.JButton btnEntryButton;
    private javax.swing.JButton btnExitButton;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JPanel pnlLowStock;
    private javax.swing.JScrollPane scrLowStock;
    private javax.swing.JLabel lblLowStockStatus;
    private javax.swing.JTable tblLowStock;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JPanel pnlMovement;
    private javax.swing.JPanel pnlMovements;
    private javax.swing.JScrollPane scrMovements;
    private javax.swing.JTable tblMovements;
    private javax.swing.JComboBox<String> cmbProduct;
    private javax.swing.JLabel lblProduct;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JLabel lblQuantity;
    // End of variables declaration//GEN-END:variables
}
