package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.controller.CustomerFrameController;
import javax.swing.SwingUtilities;

public class CustomerFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private CustomerFrameController actionController;

    public CustomerFrame() {
        this(ApplicationServices.inMemory());
    }

    public CustomerFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        actionController = new CustomerFrameController(services, this, txtName, txtCedula, txtPaymentAmount, txtPaymentDate,
                lblSelectedCustomer, tblCustomer, tblPayments);
        actionController.initialize();
    }

    private void configureWindow() {
        CalendarInput.install(txtPaymentDate);
        InputHints.install(txtName, "Ej. Ana Pérez", "Escribe el nombre completo del cliente.");
        InputHints.install(txtCedula, "10 dígitos", "Opcional. Ingresa los 10 dígitos de la cédula.");
        lblCedula.setLabelFor(txtCedula);
        InputHints.install(txtPaymentAmount, "Ej. 12.50", "Ingresa el abono en dólares. Ejemplo 12.50.");
        TableSorting.install(tblCustomer, 0, 3);
        TableSorting.install(tblPayments, 0, 1, 4);
        InputHints.describe(btnRegisterButton, "Guarda el cliente con los datos del formulario.");
        InputHints.describe(btnUpdateButton, "Actualiza el registro de la fila seleccionada.");
        InputHints.describe(btnDeleteButton, "Elimina el registro seleccionado después de confirmar.");
        InputHints.describe(btnClearButton, "Limpia el formulario y la selección.");
        InputHints.describe(btnBackButton, "Regresa al menú principal.");
        InputHints.describe(btnRegisterPaymentButton, "Registra un abono para el cliente seleccionado.");
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnRegisterButton);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlCustomer = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblCedula = new javax.swing.JLabel();
        txtCedula = new javax.swing.JTextField();
        btnRegisterButton = new javax.swing.JButton();
        btnUpdateButton = new javax.swing.JButton();
        btnDeleteButton = new javax.swing.JButton();
        btnClearButton = new javax.swing.JButton();
        scrCustomer = new javax.swing.JScrollPane();
        tblCustomer = new javax.swing.JTable();
        pnlPayment = new javax.swing.JPanel();
        lblSelectedCustomer = new javax.swing.JLabel();
        lblPaymentDate = new javax.swing.JLabel();
        txtPaymentDate = new javax.swing.JTextField();
        lblPaymentAmount = new javax.swing.JLabel();
        txtPaymentAmount = new javax.swing.JTextField();
        btnRegisterPaymentButton = new javax.swing.JButton();
        scrPayments = new javax.swing.JScrollPane();
        tblPayments = new javax.swing.JTable();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Clientes y Créditos");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Gestión de Clientes y Cuentas por Cobrar");

        pnlCustomer.setBackground(new java.awt.Color(255, 255, 255));
        pnlCustomer.setBorder(javax.swing.BorderFactory.createTitledBorder("Clientes Registrados"));

        lblName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblName.setText("Nombre del Cliente:");

        txtName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblCedula.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCedula.setText("Cédula");
        txtCedula.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnRegisterButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegisterButton.setText("Registrar");
        btnRegisterButton.setFocusPainted(false);
        btnRegisterButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerButtonActionPerformed(evt);
            }
        });

        btnUpdateButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        btnUpdateButton.setText("Actualizar");
        btnUpdateButton.setFocusPainted(false);
        btnUpdateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateButtonActionPerformed(evt);
            }
        });

        btnDeleteButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        btnDeleteButton.setText("Eliminar");
        btnDeleteButton.setFocusPainted(false);
        btnDeleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteButtonActionPerformed(evt);
            }
        });

        btnClearButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        btnClearButton.setText("Limpiar");
        btnClearButton.setFocusPainted(false);
        btnClearButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearButtonActionPerformed(evt);
            }
        });

        tblCustomer.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre del Cliente", "Cédula", "Saldo Pendiente (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrCustomer.setViewportView(tblCustomer);

        javax.swing.GroupLayout customerPanelLayout = new javax.swing.GroupLayout(pnlCustomer);
        pnlCustomer.setLayout(customerPanelLayout);
        customerPanelLayout.setHorizontalGroup(
            customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customerPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customerPanelLayout.createSequentialGroup()
                        .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(lblCedula)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnRegisterButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnUpdateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnDeleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnClearButton, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE))
                    .addComponent(scrCustomer))
                .addGap(12, 12, 12))
        );
        customerPanelLayout.setVerticalGroup(
            customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customerPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblName)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCedula)
                    .addComponent(txtCedula, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegisterButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDeleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClearButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlPayment.setBackground(new java.awt.Color(255, 255, 255));
        pnlPayment.setBorder(javax.swing.BorderFactory.createTitledBorder("Registro de Abonos a Crédito"));

        lblSelectedCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSelectedCustomer.setText("Cliente seleccionado: Ninguno");

        lblPaymentDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPaymentDate.setText("Fecha Abono:");

        txtPaymentDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblPaymentAmount.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPaymentAmount.setText("Monto (USD):");

        txtPaymentAmount.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnRegisterPaymentButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegisterPaymentButton.setText("Registrar Abono");
        btnRegisterPaymentButton.setFocusPainted(false);
        btnRegisterPaymentButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerPaymentButtonActionPerformed(evt);
            }
        });

        tblPayments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Pago", "ID Cliente", "Cliente", "Fecha", "Monto (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrPayments.setViewportView(tblPayments);

        javax.swing.GroupLayout paymentPanelLayout = new javax.swing.GroupLayout(pnlPayment);
        pnlPayment.setLayout(paymentPanelLayout);
        paymentPanelLayout.setHorizontalGroup(
            paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paymentPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSelectedCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(paymentPanelLayout.createSequentialGroup()
                        .addComponent(lblPaymentDate, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentDate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblPaymentAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(btnRegisterPaymentButton, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(scrPayments))
                .addGap(12, 12, 12))
        );
        paymentPanelLayout.setVerticalGroup(
            paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paymentPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblSelectedCustomer)
                .addGap(8, 8, 8)
                .addGroup(paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaymentDate)
                    .addComponent(txtPaymentDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPaymentAmount)
                    .addComponent(txtPaymentAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegisterPaymentButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrPayments, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(pnlCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlPayment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(pnlCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlPayment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
    }// </editor-fold>//GEN-END:initComponents

    private void registerButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerButtonActionPerformed
        actionController.register();
    }//GEN-LAST:event_registerButtonActionPerformed

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateButtonActionPerformed
        actionController.update();
    }//GEN-LAST:event_updateButtonActionPerformed

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteButtonActionPerformed
        actionController.delete();
    }//GEN-LAST:event_deleteButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        actionController.clear();
    }//GEN-LAST:event_clearButtonActionPerformed

    private void registerPaymentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerPaymentButtonActionPerformed
        actionController.registerPayment();
    }//GEN-LAST:event_registerPaymentButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        new ec.edu.espe.systemliquorstore.controller.MainMenuController(services).returnToMenu(this);
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblBack;
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnClearButton;
    private javax.swing.JPanel pnlCustomer;
    private javax.swing.JScrollPane scrCustomer;
    private javax.swing.JTable tblCustomer;
    private javax.swing.JButton btnDeleteButton;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JTextField txtName;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextField txtCedula;
    private javax.swing.JLabel lblCedula;
    private javax.swing.JTextField txtPaymentAmount;
    private javax.swing.JLabel lblPaymentAmount;
    private javax.swing.JTextField txtPaymentDate;
    private javax.swing.JLabel lblPaymentDate;
    private javax.swing.JPanel pnlPayment;
    private javax.swing.JScrollPane scrPayments;
    private javax.swing.JTable tblPayments;
    private javax.swing.JButton btnRegisterButton;
    private javax.swing.JButton btnRegisterPaymentButton;
    private javax.swing.JLabel lblSelectedCustomer;
    private javax.swing.JButton btnUpdateButton;
    // End of variables declaration//GEN-END:variables
}
