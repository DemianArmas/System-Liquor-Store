package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.Locale;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class CustomerFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private DefaultTableModel customerModel;
    private DefaultTableModel paymentModel;

    public CustomerFrame() {
        this(ApplicationServices.inMemory());
    }

    public CustomerFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTables();
        configureWindow();
        paymentDateField.setText(ViewDialogs.today());
        refreshAll();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(registerButton);
    }

    private void configureTables() {
        customerModel = (DefaultTableModel) customerTable.getModel();
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.getTableHeader().setReorderingAllowed(false);
        customerTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && customerTable.getSelectedRow() >= 0) {
                populateSelectedCustomer();
            }
        });

        paymentModel = (DefaultTableModel) paymentsTable.getModel();
        paymentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        paymentsTable.getTableHeader().setReorderingAllowed(false);
    }

    private void registerCustomer() {
        String name = nameField.getText();
        if (!Validation.isText(name)) {
            ViewDialogs.warn(this, "El nombre del cliente es obligatorio.");
            return;
        }
        if (!ViewDialogs.confirm(this, "¿Registrar cliente " + name.trim() + "?")) {
            return;
        }
        try {
            Customer created = services.customers().registerCustomer(name);
            clearCustomerFields();
            refreshAll();
            ViewDialogs.info(this, "Cliente registrado con ID " + created.getCustomerId() + ".");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void updateCustomer() {
        int id = getSelectedCustomerId();
        if (id < 0) {
            return;
        }
        String name = nameField.getText();
        if (!Validation.isText(name)) {
            ViewDialogs.warn(this, "El nombre del cliente es obligatorio.");
            return;
        }
        if (!ViewDialogs.confirm(this, "¿Actualizar datos del cliente #" + id + "?")) {
            return;
        }
        try {
            services.customers().updateCustomer(id, name);
            clearCustomerFields();
            refreshAll();
            ViewDialogs.info(this, "Cliente actualizado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void deleteCustomer() {
        int id = getSelectedCustomerId();
        if (id < 0) {
            return;
        }
        if (!ViewDialogs.confirm(this, "¿Eliminar cliente #" + id + "?")) {
            return;
        }
        try {
            services.customers().deleteCustomer(id);
            clearCustomerFields();
            refreshAll();
            ViewDialogs.info(this, "Cliente eliminado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void registerPayment() {
        int id = getSelectedCustomerId();
        if (id < 0) {
            return;
        }
        String date = paymentDateField.getText().trim();
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(this, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        try {
            double amount = Double.parseDouble(paymentAmountField.getText().trim());
            if (!ViewDialogs.confirm(this, "¿Registrar abono de " + ViewDialogs.money(amount) + " para el cliente #" + id + "?")) {
                return;
            }
            CustomerPayment payment = services.customers().registerPayment(id, date, amount);
            paymentAmountField.setText("");
            refreshAll();
            ViewDialogs.info(this, "Abono #" + payment.getPaymentId() + " registrado. Nuevo saldo: "
                    + ViewDialogs.money(services.customers().getOutstandingBalance(id)));
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese un monto numérico válido para el abono.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private int getSelectedCustomerId() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            ViewDialogs.warn(this, "Seleccione un cliente de la tabla.");
            return -1;
        }
        return Integer.parseInt(String.valueOf(customerModel.getValueAt(row, 0)));
    }

    private void populateSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        int id = Integer.parseInt(String.valueOf(customerModel.getValueAt(row, 0)));
        Customer customer = services.customers().findCustomer(id);
        if (customer != null) {
            nameField.setText(customer.getName());
            double balance = services.customers().getOutstandingBalance(id);
            selectedCustomerLabel.setText("Cliente seleccionado: #" + id + " - " + customer.getName()
                    + " | Saldo pendiente: " + ViewDialogs.money(balance));
        }
    }

    private void clearCustomerFields() {
        nameField.setText("");
        paymentAmountField.setText("");
        customerTable.clearSelection();
        selectedCustomerLabel.setText("Cliente seleccionado: Ninguno");
        nameField.requestFocus();
    }

    private void refreshAll() {
        refreshCustomerTable();
        refreshPaymentsTable();
    }

    private void refreshCustomerTable() {
        customerModel.setRowCount(0);
        for (Customer customer : services.customers().getCustomers()) {
            double balance = services.customers().getOutstandingBalance(customer.getCustomerId());
            customerModel.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getName(),
                String.format(Locale.US, "%.2f", balance)
            });
        }
    }

    private void refreshPaymentsTable() {
        paymentModel.setRowCount(0);
        for (CustomerPayment payment : services.customers().getPayments()) {
            Customer customer = services.customers().findCustomer(payment.getCustomerId());
            String customerName = customer != null ? customer.getName() : "Cliente #" + payment.getCustomerId();
            paymentModel.addRow(new Object[]{
                payment.getPaymentId(),
                payment.getCustomerId(),
                customerName,
                payment.getDate(),
                String.format(Locale.US, "%.2f", payment.getAmount())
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
        customerPanel = new javax.swing.JPanel();
        nameLabel = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        registerButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        customerScrollPane = new javax.swing.JScrollPane();
        customerTable = new javax.swing.JTable();
        paymentPanel = new javax.swing.JPanel();
        selectedCustomerLabel = new javax.swing.JLabel();
        paymentDateLabel = new javax.swing.JLabel();
        paymentDateField = new javax.swing.JTextField();
        paymentAmountLabel = new javax.swing.JLabel();
        paymentAmountField = new javax.swing.JTextField();
        registerPaymentButton = new javax.swing.JButton();
        paymentsScrollPane = new javax.swing.JScrollPane();
        paymentsTable = new javax.swing.JTable();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Clientes y Créditos");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Gestión de Clientes y Cuentas por Cobrar (US-005)");

        customerPanel.setBackground(new java.awt.Color(255, 255, 255));
        customerPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Clientes Registrados"));

        nameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        nameLabel.setText("Nombre del Cliente:");

        nameField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        registerButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        registerButton.setText("Registrar");
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerButtonActionPerformed(evt);
            }
        });

        updateButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        updateButton.setText("Actualizar");
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateButtonActionPerformed(evt);
            }
        });

        deleteButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        deleteButton.setText("Eliminar");
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteButtonActionPerformed(evt);
            }
        });

        clearButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        clearButton.setText("Limpiar");
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearButtonActionPerformed(evt);
            }
        });

        customerTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre del Cliente", "Saldo Pendiente (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        customerScrollPane.setViewportView(customerTable);

        javax.swing.GroupLayout customerPanelLayout = new javax.swing.GroupLayout(customerPanel);
        customerPanel.setLayout(customerPanelLayout);
        customerPanelLayout.setHorizontalGroup(
            customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customerPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customerPanelLayout.createSequentialGroup()
                        .addComponent(nameLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(nameField, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(registerButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(updateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(clearButton, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE))
                    .addComponent(customerScrollPane))
                .addGap(12, 12, 12))
        );
        customerPanelLayout.setVerticalGroup(
            customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customerPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(customerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLabel)
                    .addComponent(nameField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(registerButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(updateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(clearButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(customerScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        paymentPanel.setBackground(new java.awt.Color(255, 255, 255));
        paymentPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Registro de Abonos a Crédito"));

        selectedCustomerLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        selectedCustomerLabel.setText("Cliente seleccionado: Ninguno");

        paymentDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        paymentDateLabel.setText("Fecha Abono:");

        paymentDateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        paymentAmountLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        paymentAmountLabel.setText("Monto (USD):");

        paymentAmountField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        registerPaymentButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        registerPaymentButton.setText("Registrar Abono");
        registerPaymentButton.setFocusPainted(false);
        registerPaymentButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registerPaymentButtonActionPerformed(evt);
            }
        });

        paymentsTable.setModel(new javax.swing.table.DefaultTableModel(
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
        paymentsScrollPane.setViewportView(paymentsTable);

        javax.swing.GroupLayout paymentPanelLayout = new javax.swing.GroupLayout(paymentPanel);
        paymentPanel.setLayout(paymentPanelLayout);
        paymentPanelLayout.setHorizontalGroup(
            paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paymentPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(selectedCustomerLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(paymentPanelLayout.createSequentialGroup()
                        .addComponent(paymentDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(paymentDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(paymentAmountLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(paymentAmountField, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(registerPaymentButton, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(paymentsScrollPane))
                .addGap(12, 12, 12))
        );
        paymentPanelLayout.setVerticalGroup(
            paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paymentPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(selectedCustomerLabel)
                .addGap(8, 8, 8)
                .addGroup(paymentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(paymentDateLabel)
                    .addComponent(paymentDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(paymentAmountLabel)
                    .addComponent(paymentAmountField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(registerPaymentButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(paymentsScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(customerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(paymentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(customerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(paymentPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void registerButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerButtonActionPerformed
        registerCustomer();
    }//GEN-LAST:event_registerButtonActionPerformed

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateButtonActionPerformed
        updateCustomer();
    }//GEN-LAST:event_updateButtonActionPerformed

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteButtonActionPerformed
        deleteCustomer();
    }//GEN-LAST:event_deleteButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        clearCustomerFields();
    }//GEN-LAST:event_clearButtonActionPerformed

    private void registerPaymentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerPaymentButtonActionPerformed
        registerPayment();
    }//GEN-LAST:event_registerPaymentButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel backButtonLabel;
    private javax.swing.JButton backButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JPanel customerPanel;
    private javax.swing.JScrollPane customerScrollPane;
    private javax.swing.JTable customerTable;
    private javax.swing.JButton deleteButton;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTextField paymentAmountField;
    private javax.swing.JLabel paymentAmountLabel;
    private javax.swing.JTextField paymentDateField;
    private javax.swing.JLabel paymentDateLabel;
    private javax.swing.JPanel paymentPanel;
    private javax.swing.JScrollPane paymentsScrollPane;
    private javax.swing.JTable paymentsTable;
    private javax.swing.JButton registerButton;
    private javax.swing.JButton registerPaymentButton;
    private javax.swing.JLabel selectedCustomerLabel;
    private javax.swing.JButton updateButton;
    // End of variables declaration//GEN-END:variables
}
