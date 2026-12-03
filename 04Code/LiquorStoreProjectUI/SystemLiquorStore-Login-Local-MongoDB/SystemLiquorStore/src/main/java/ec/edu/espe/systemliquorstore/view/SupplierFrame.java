package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SupplierFrame extends javax.swing.JFrame {

    private static final int ID_COLUMN_INDEX = 0;

    private final ApplicationServices services;
    private DefaultTableModel tableModel;

    public SupplierFrame() {
        this(ApplicationServices.inMemory());
    }

    public SupplierFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTable();
        configureWindow();
        refreshSupplierTable();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(registerButton);
    }

    private void configureTable() {
        tableModel = (DefaultTableModel) supplierTable.getModel();
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        supplierTable.getTableHeader().setReorderingAllowed(false);
        supplierTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && supplierTable.getSelectedRow() >= 0) {
                populateFormFromSelectedRow();
            }
        });
    }

    private void registerSupplier() {
        String name = nameField.getText();
        String contact = contactField.getText();

        if (!areFieldsValid(name, contact)) {
            return;
        }
        if (!confirmAction("¿Desea registrar este proveedor en memoria?")) {
            return;
        }

        try {
            Supplier createdSupplier = services.suppliers().registerSupplier(name, contact);
            clearInputFields();
            refreshSupplierTable();
            showInformation("Proveedor registrado con ID " + createdSupplier.getSupplierId()
                    + " (pendiente conexión a MongoDB).");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            showWarning(exception.getMessage());
        }
    }

    private void updateSupplier() {
        int supplierId = getSelectedSupplierId();
        if (supplierId < 0) {
            return;
        }

        String name = nameField.getText();
        String contact = contactField.getText();
        if (!areFieldsValid(name, contact)) {
            return;
        }
        if (!confirmAction("¿Desea actualizar los datos del proveedor seleccionado?")) {
            return;
        }

        try {
            services.store().updateSupplier(supplierId, name, contact);
            clearInputFields();
            refreshSupplierTable();
            showInformation("Proveedor actualizado correctamente en memoria.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            showWarning(exception.getMessage());
        }
    }

    private void deleteSupplier() {
        int supplierId = getSelectedSupplierId();
        if (supplierId < 0) {
            return;
        }
        if (!confirmAction("¿Desea eliminar el proveedor seleccionado?")) {
            return;
        }

        try {
            services.store().deleteSupplier(supplierId);
            clearInputFields();
            refreshSupplierTable();
            showInformation("Proveedor eliminado correctamente de la sesión.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            showWarning(exception.getMessage());
        }
    }

    private boolean areFieldsValid(String name, String contact) {
        if (!Validation.isText(name) || !Validation.isText(contact)) {
            showWarning("El nombre y el contacto del proveedor son obligatorios.");
            return false;
        }
        return true;
    }

    private int getSelectedSupplierId() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Seleccione un proveedor de la tabla.");
            return -1;
        }
        return Integer.parseInt(String.valueOf(tableModel.getValueAt(selectedRow, ID_COLUMN_INDEX)));
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        int supplierId = Integer.parseInt(String.valueOf(tableModel.getValueAt(selectedRow, ID_COLUMN_INDEX)));
        Supplier supplier = services.store().findSupplier(supplierId);
        if (supplier != null) {
            nameField.setText(supplier.getName());
            contactField.setText(supplier.getContact());
        }
    }

    private void clearInputFields() {
        nameField.setText("");
        contactField.setText("");
        supplierTable.clearSelection();
        nameField.requestFocus();
    }

    private void refreshSupplierTable() {
        tableModel.setRowCount(0);
        for (Supplier supplier : services.store().getSuppliers()) {
            tableModel.addRow(new Object[]{
                supplier.getSupplierId(),
                supplier.getName(),
                supplier.getContact()
            });
        }
    }

    private void returnToMainMenu() {
        MainMenuFrame mainMenuFrame = new MainMenuFrame(services);
        mainMenuFrame.setVisible(true);
        dispose();
    }

    private boolean confirmAction(String message) {
        Object[] options = {"Sí", "No"};
        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]
        );
        return choice == JOptionPane.YES_OPTION;
    }

    private void showInformation(String message) {
        JOptionPane.showMessageDialog(this, message, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        headerLabel = new javax.swing.JLabel();
        formPanel = new javax.swing.JPanel();
        nameLabel = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        contactLabel = new javax.swing.JLabel();
        contactField = new javax.swing.JTextField();
        registerButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        tableScrollPane = new javax.swing.JScrollPane();
        supplierTable = new javax.swing.JTable();
        noticeLabel = new javax.swing.JLabel();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Proveedores");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Gestión de Proveedores");

        formPanel.setBackground(new java.awt.Color(255, 255, 255));
        formPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del Proveedor"));

        nameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        nameLabel.setText("Nombre / Razón Social:");

        nameField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        contactLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        contactLabel.setText("Contacto (Teléfono / Correo):");

        contactField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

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

        javax.swing.GroupLayout formPanelLayout = new javax.swing.GroupLayout(formPanel);
        formPanel.setLayout(formPanelLayout);
        formPanelLayout.setHorizontalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(formPanelLayout.createSequentialGroup()
                        .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(contactLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameField)
                            .addComponent(contactField)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, formPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(registerButton, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(updateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(clearButton, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(14, 14, 14))
        );
        formPanelLayout.setVerticalGroup(
            formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLabel)
                    .addComponent(nameField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(contactLabel)
                    .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(formPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(registerButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(updateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(clearButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        supplierTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Contacto"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableScrollPane.setViewportView(supplierTable);

        noticeLabel.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        noticeLabel.setForeground(new java.awt.Color(108, 117, 125));
        noticeLabel.setText("Modo sin persistencia: datos solo en memoria (pendiente conexión a MongoDB).");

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
                    .addComponent(formPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tableScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addComponent(noticeLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(headerLabel)
                .addGap(14, 14, 14)
                .addComponent(formPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(tableScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(noticeLabel)
                    .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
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
        registerSupplier();
    }//GEN-LAST:event_registerButtonActionPerformed

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateButtonActionPerformed
        updateSupplier();
    }//GEN-LAST:event_updateButtonActionPerformed

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteButtonActionPerformed
        deleteSupplier();
    }//GEN-LAST:event_deleteButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        clearInputFields();
    }//GEN-LAST:event_clearButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SupplierFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JTextField contactField;
    private javax.swing.JLabel contactLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JPanel formPanel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JLabel noticeLabel;
    private javax.swing.JButton registerButton;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JTable supplierTable;
    private javax.swing.JButton updateButton;
    // End of variables declaration//GEN-END:variables
}
