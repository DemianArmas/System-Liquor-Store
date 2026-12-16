package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.DailyCashFrameController;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.ui.CalendarInput;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.TableSorting;
import ec.edu.espe.systemliquorstore.util.Formatting;
import java.awt.Color;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

public class DailyCashFrame extends javax.swing.JFrame {

    private final DailyCashFrameController controller;

    public DailyCashFrame() {
        this(new DailyCashFrameController());
    }

    public DailyCashFrame(DailyCashFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        TableSorting.singleSelection(tblExpenses);
        controller.initialize(this);
    }

    public String date() {
        return txtDate.getText();
    }

    public String openingCash() {
        return txtOpeningCash.getText();
    }

    public String description() {
        return txtExpenseDescription.getText();
    }

    public String expenseAmount() {
        return txtExpenseAmount.getText();
    }

    public String countedCash() {
        return txtCountedCash.getText();
    }

    public void setDate(String date) {
        txtDate.setText(date);
    }

    public void clearOpening() {
        txtOpeningCash.setText("");
    }

    public void clearExpense() {
        txtExpenseDescription.setText("");
        txtExpenseAmount.setText("");
    }

    public void clearCount() {
        txtCountedCash.setText("");
    }

    public void showClosedCash(String selectedDate, double sales, double payments) {
        ((DefaultTableModel) tblExpenses.getModel()).setRowCount(0);
        lblStatus.setForeground(new Color(180, 35, 24));
        lblStatus.setText("Estado: Caja no abierta para " + selectedDate);
        lblOpeningSummary.setText("Efectivo Inicial: USD 0.00");
        lblCashSalesSummary.setText("Ventas Contado del Día: " + Formatting.money(sales));
        lblPaymentsSummary.setText("Abonos Clientes del Día: " + Formatting.money(payments));
        lblExpensesSummary.setText("Total Gastos: USD 0.00");
        lblExpectedCashSummary.setText("Efectivo Esperado: USD 0.00");
        lblCountedCashSummary.setText("Efectivo Contado: No registrado");
        lblDifferenceSummary.setText("Diferencia de Arqueo: Pendiente");
    }

    public void showOpenCash(DailyCashRecord record, double sales, double payments, double expected, Double difference) {
        DefaultTableModel expensesModel = (DefaultTableModel) tblExpenses.getModel();
        expensesModel.setRowCount(0);
        lblStatus.setForeground(new Color(25, 135, 84));
        lblStatus.setText("Estado: Caja ABIERTA (" + record.getDate() + ")");
        lblOpeningSummary.setText("Efectivo Inicial: " + Formatting.money(record.getOpeningCash()));
        lblCashSalesSummary.setText("Ventas Contado del Día: " + Formatting.money(sales));
        lblPaymentsSummary.setText("Abonos Clientes del Día: " + Formatting.money(payments));
        lblExpensesSummary.setText("Total Gastos: " + Formatting.money(record.getTotalExpenses()));
        lblExpectedCashSummary.setText("Efectivo Esperado: " + Formatting.money(expected));
        if (difference != null) {
            lblCountedCashSummary.setText("Efectivo Contado: " + Formatting.money(record.getCountedCash()));
            String tag = difference == 0 ? " (Cuadrado)" : (difference > 0 ? " (Sobrante)" : " (Faltante)");
            lblDifferenceSummary.setText("Diferencia de Arqueo: " + Formatting.money(difference) + tag);
        } else {
            lblCountedCashSummary.setText("Efectivo Contado: Pendiente de arqueo");
            lblDifferenceSummary.setText("Diferencia de Arqueo: Pendiente");
        }
        int rowIndex = 0;
        for (CashExpense expense : record.getExpenses()) {
            expensesModel.addRow(new Object[]{
                ++rowIndex,
                expense.getDescription(),
                String.format(Locale.US, "%.2f", expense.getAmount())
            });
        }
    }

    private void configureWindow() {
        CalendarInput.install(txtDate);
        InputHints.install(txtOpeningCash, "Ej. 25.00", "Monto inicial en dólares. Ejemplo 25.00.");
        InputHints.install(txtExpenseDescription, "Ej. Transporte", "Indica el motivo del gasto. Ejemplo Transporte.");
        InputHints.install(txtExpenseAmount, "Ej. 3.50", "Monto del gasto en dólares. Ejemplo 3.50.");
        InputHints.install(txtCountedCash, "Ej. 40.00", "Efectivo contado al hacer el arqueo.");
        TableSorting.install(tblExpenses, 0, 2);
        InputHints.describe(btnLoadDateButton, "Consulta la caja de la fecha seleccionada.");
        InputHints.describe(btnOpenCashButton, "Abre la caja con el monto inicial.");
        InputHints.describe(btnAddExpenseButton, "Registra el gasto en la caja de la fecha seleccionada.");
        InputHints.describe(btnRecordCountButton, "Guarda el efectivo contado para el arqueo.");
        InputHints.describe(btnBackButton, "Regresa al menú principal.");
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnOpenCashButton);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlOpen = new javax.swing.JPanel();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        btnLoadDateButton = new javax.swing.JButton();
        lblOpeningCash = new javax.swing.JLabel();
        txtOpeningCash = new javax.swing.JTextField();
        btnOpenCashButton = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlOperations = new javax.swing.JPanel();
        lblExpenseDescription = new javax.swing.JLabel();
        txtExpenseDescription = new javax.swing.JTextField();
        lblExpenseAmount = new javax.swing.JLabel();
        txtExpenseAmount = new javax.swing.JTextField();
        btnAddExpenseButton = new javax.swing.JButton();
        lblCountedCash = new javax.swing.JLabel();
        txtCountedCash = new javax.swing.JTextField();
        btnRecordCountButton = new javax.swing.JButton();
        pnlSummary = new javax.swing.JPanel();
        lblOpeningSummary = new javax.swing.JLabel();
        lblCashSalesSummary = new javax.swing.JLabel();
        lblPaymentsSummary = new javax.swing.JLabel();
        lblExpensesSummary = new javax.swing.JLabel();
        lblExpectedCashSummary = new javax.swing.JLabel();
        lblCountedCashSummary = new javax.swing.JLabel();
        lblDifferenceSummary = new javax.swing.JLabel();
        scrExpenses = new javax.swing.JScrollPane();
        tblExpenses = new javax.swing.JTable();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Caja Diaria");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Cierre y Arqueo de Caja Diaria");

        pnlOpen.setBackground(new java.awt.Color(255, 255, 255));
        pnlOpen.setBorder(javax.swing.BorderFactory.createTitledBorder("Apertura y Consulta de Caja por Fecha"));

        lblDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblDate.setText("Fecha:");

        txtDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnLoadDateButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnLoadDateButton.setText("Consultar");
        btnLoadDateButton.setFocusPainted(false);
        btnLoadDateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loadDateButtonActionPerformed(evt);
            }
        });

        lblOpeningCash.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblOpeningCash.setText("Efectivo Inicial (USD):");

        txtOpeningCash.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnOpenCashButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnOpenCashButton.setText("Abrir Caja");
        btnOpenCashButton.setFocusPainted(false);
        btnOpenCashButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                openCashButtonActionPerformed(evt);
            }
        });

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStatus.setText("Estado de caja");

        javax.swing.GroupLayout openPanelLayout = new javax.swing.GroupLayout(pnlOpen);
        pnlOpen.setLayout(openPanelLayout);
        openPanelLayout.setHorizontalGroup(
            openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(openPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(openPanelLayout.createSequentialGroup()
                        .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnLoadDateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(22, 22, 22)
                        .addComponent(lblOpeningCash, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtOpeningCash, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnOpenCashButton, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        openPanelLayout.setVerticalGroup(
            openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(openPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDate)
                    .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLoadDateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOpeningCash)
                    .addComponent(txtOpeningCash, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnOpenCashButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(lblStatus)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        pnlOperations.setBackground(new java.awt.Color(255, 255, 255));
        pnlOperations.setBorder(javax.swing.BorderFactory.createTitledBorder("Gastos Menores y Conteo Físico"));

        lblExpenseDescription.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblExpenseDescription.setText("Descripción Gasto:");

        txtExpenseDescription.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblExpenseAmount.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblExpenseAmount.setText("Monto (USD):");

        txtExpenseAmount.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnAddExpenseButton.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnAddExpenseButton.setText("Registrar Gasto");
        btnAddExpenseButton.setFocusPainted(false);
        btnAddExpenseButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addExpenseButtonActionPerformed(evt);
            }
        });

        lblCountedCash.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblCountedCash.setText("Efectivo Contado Físicamente (USD):");

        txtCountedCash.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnRecordCountButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRecordCountButton.setText("Registrar Conteo Físico");
        btnRecordCountButton.setFocusPainted(false);
        btnRecordCountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recordCountButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout operationsPanelLayout = new javax.swing.GroupLayout(pnlOperations);
        pnlOperations.setLayout(operationsPanelLayout);
        operationsPanelLayout.setHorizontalGroup(
            operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(operationsPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(operationsPanelLayout.createSequentialGroup()
                        .addComponent(lblExpenseDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtExpenseDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(lblExpenseAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtExpenseAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnAddExpenseButton, javax.swing.GroupLayout.DEFAULT_SIZE, 174, Short.MAX_VALUE))
                    .addGroup(operationsPanelLayout.createSequentialGroup()
                        .addComponent(lblCountedCash, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCountedCash, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btnRecordCountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        operationsPanelLayout.setVerticalGroup(
            operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(operationsPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblExpenseDescription)
                    .addComponent(txtExpenseDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblExpenseAmount)
                    .addComponent(txtExpenseAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddExpenseButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCountedCash)
                    .addComponent(txtCountedCash, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRecordCountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlSummary.setBackground(new java.awt.Color(255, 255, 255));
        pnlSummary.setBorder(javax.swing.BorderFactory.createTitledBorder("Resumen de Movimientos y Cuadre de Caja"));

        lblOpeningSummary.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblOpeningSummary.setText("Efectivo Inicial: USD 0.00");

        lblCashSalesSummary.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblCashSalesSummary.setText("Ventas Contado del Día: USD 0.00");

        lblPaymentsSummary.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPaymentsSummary.setText("Abonos Clientes del Día: USD 0.00");

        lblExpensesSummary.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblExpensesSummary.setText("Total Gastos: USD 0.00");

        lblExpectedCashSummary.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblExpectedCashSummary.setText("Efectivo Esperado: USD 0.00");

        lblCountedCashSummary.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblCountedCashSummary.setText("Efectivo Contado: No registrado");

        lblDifferenceSummary.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblDifferenceSummary.setText("Diferencia de Arqueo: Pendiente");

        tblExpenses.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Descripción del Gasto", "Monto (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrExpenses.setViewportView(tblExpenses);

        javax.swing.GroupLayout summaryPanelLayout = new javax.swing.GroupLayout(pnlSummary);
        pnlSummary.setLayout(summaryPanelLayout);
        summaryPanelLayout.setHorizontalGroup(
            summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(summaryPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblOpeningSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblCashSalesSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblPaymentsSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblExpensesSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblExpectedCashSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblCountedCashSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(lblDifferenceSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addComponent(scrExpenses)
                .addGap(12, 12, 12))
        );
        summaryPanelLayout.setVerticalGroup(
            summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(summaryPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(scrExpenses, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(summaryPanelLayout.createSequentialGroup()
                        .addComponent(lblOpeningSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblCashSalesSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblPaymentsSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblExpensesSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblExpectedCashSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblCountedCashSummary)
                        .addGap(6, 6, 6)
                        .addComponent(lblDifferenceSummary)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13));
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
                    .addComponent(pnlOpen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlOperations, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(pnlOpen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlOperations, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlSummary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void loadDateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loadDateButtonActionPerformed
        controller.refresh();
    }//GEN-LAST:event_loadDateButtonActionPerformed

    private void openCashButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_openCashButtonActionPerformed
        controller.openCash();
    }//GEN-LAST:event_openCashButtonActionPerformed

    private void addExpenseButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addExpenseButtonActionPerformed
        controller.addExpense();
    }//GEN-LAST:event_addExpenseButtonActionPerformed

    private void recordCountButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recordCountButtonActionPerformed
        controller.recordCount();
    }//GEN-LAST:event_recordCountButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {
        controller.returnToMenu();
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnAddExpenseButton;
    private javax.swing.JButton btnBackButton;
    private javax.swing.JLabel lblCashSalesSummary;
    private javax.swing.JTextField txtCountedCash;
    private javax.swing.JLabel lblCountedCash;
    private javax.swing.JLabel lblCountedCashSummary;
    private javax.swing.JTextField txtDate;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDifferenceSummary;
    private javax.swing.JLabel lblExpectedCashSummary;
    private javax.swing.JTextField txtExpenseAmount;
    private javax.swing.JLabel lblExpenseAmount;
    private javax.swing.JTextField txtExpenseDescription;
    private javax.swing.JLabel lblExpenseDescription;
    private javax.swing.JScrollPane scrExpenses;
    private javax.swing.JLabel lblExpensesSummary;
    private javax.swing.JTable tblExpenses;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JButton btnLoadDateButton;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JButton btnOpenCashButton;
    private javax.swing.JPanel pnlOpen;
    private javax.swing.JTextField txtOpeningCash;
    private javax.swing.JLabel lblOpeningCash;
    private javax.swing.JLabel lblOpeningSummary;
    private javax.swing.JPanel pnlOperations;
    private javax.swing.JLabel lblPaymentsSummary;
    private javax.swing.JButton btnRecordCountButton;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlSummary;
    //GEN-END:variables
}
