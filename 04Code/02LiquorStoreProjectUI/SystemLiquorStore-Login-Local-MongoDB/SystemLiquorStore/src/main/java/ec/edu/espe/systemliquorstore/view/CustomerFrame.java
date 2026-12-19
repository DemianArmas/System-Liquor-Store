package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.CustomerFrameController;
import ec.edu.espe.systemliquorstore.port.CustomerView;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.CustomerPaymentsView;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.RecordActions;

public class CustomerFrame extends javax.swing.JFrame implements CustomerView {

    private final CustomerFrameController controller;

    public CustomerFrame() {
        this(new CustomerFrameController());
    }

    public CustomerFrame(CustomerFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        CustomerPaymentsView payments = new CustomerPaymentsView(tblCustomer, tblPayments,
                lblSelectedCustomer, txtPaymentAmount, txtPaymentDate);
        controller.initialize(this, payments);
        RecordActions.addBar(this, RecordActions.button("Edit payment", controller::editPayment),
                RecordActions.button("Delete payment", controller::deletePayment));
    }

    public String customerName() {
        return txtName.getText();
    }

    public String nationalId() {
        return txtNationalId.getText();
    }

    public void focusNationalId() {
        txtNationalId.requestFocusInWindow();
    }

    public void showCustomer(String name, String nationalId) {
        txtName.setText(name);
        txtNationalId.setText(nationalId);
    }

    public void clearFields() {
        txtName.setText("");
        txtNationalId.setText("");
        txtPaymentAmount.setText("");
        tblCustomer.clearSelection();
        lblSelectedCustomer.setText("Selected customer: None");
        txtName.requestFocus();
    }

    private void configureWindow() {
        InputHints.install(txtName, "e.g. Ana Pérez", "Enter the customer's full name.");
        InputHints.install(txtNationalId, "10 digits", "Optional. Enter a 10-digit national ID.");
        lblNationalId.setLabelFor(txtNationalId);
        InputHints.describe(btnRegisterButton, "Save the new customer.");
        InputHints.describe(btnUpdateButton, "Update the selected record.");
        InputHints.describe(btnDeleteButton, "Confirm and delete the selected record.");
        InputHints.describe(btnClearButton, "Clear the form and selection.");
        InputHints.describe(btnBackButton, "Return to the main menu.");
        InputHints.describe(btnRegisterPaymentButton, "Record a payment for the selected customer.");
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnRegisterButton);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlCustomer = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblNationalId = new javax.swing.JLabel();
        txtNationalId = new javax.swing.JTextField();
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
        setTitle("Licorería El Gato - Customers and credit");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Customers and credit");

        pnlCustomer.setBackground(new java.awt.Color(255, 255, 255));
        pnlCustomer.setBorder(javax.swing.BorderFactory.createTitledBorder("Registered customers"));

        lblName.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblName.setText("Customer name:");

        txtName.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblNationalId.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblNationalId.setText("National ID");
        txtNationalId.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnRegisterButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRegisterButton.setText("Register");
        btnRegisterButton.setFocusPainted(false);
        btnRegisterButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerButtonActionPerformed(evt);
            }
        });

        btnUpdateButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnUpdateButton.setText("Update");
        btnUpdateButton.setFocusPainted(false);
        btnUpdateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateButtonActionPerformed(evt);
            }
        });

        btnDeleteButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnDeleteButton.setText("Delete");
        btnDeleteButton.setFocusPainted(false);
        btnDeleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteButtonActionPerformed(evt);
            }
        });

        btnClearButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnClearButton.setText("Clear");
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
                "ID", "Customer name", "National ID", "Outstanding balance (USD)"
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
                        .addComponent(lblNationalId)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNationalId, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(lblNationalId)
                    .addComponent(txtNationalId, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegisterButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDeleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClearButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlPayment.setBackground(new java.awt.Color(255, 255, 255));
        pnlPayment.setBorder(javax.swing.BorderFactory.createTitledBorder("Credit payments"));

        lblSelectedCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSelectedCustomer.setText("Selected customer: None");

        lblPaymentDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPaymentDate.setText("Payment date:");

        txtPaymentDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblPaymentAmount.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPaymentAmount.setText("Amount (USD):");

        txtPaymentAmount.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnRegisterPaymentButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRegisterPaymentButton.setText("Record payment");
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
                "Payment ID", "Customer ID", "Customer", "Date", "Amount (USD)"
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
    }//GEN-END:initComponents

    private void registerButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerButtonActionPerformed
        controller.register();
    }//GEN-LAST:event_registerButtonActionPerformed

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateButtonActionPerformed
        controller.update();
    }//GEN-LAST:event_updateButtonActionPerformed

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteButtonActionPerformed
        controller.delete();
    }//GEN-LAST:event_deleteButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        controller.clear();
    }//GEN-LAST:event_clearButtonActionPerformed

    private void registerPaymentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerPaymentButtonActionPerformed
        controller.registerPayment();
    }//GEN-LAST:event_registerPaymentButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        controller.returnToMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    //GEN-BEGIN:variables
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
    private javax.swing.JTextField txtNationalId;
    private javax.swing.JLabel lblNationalId;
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
    //GEN-END:variables
}
