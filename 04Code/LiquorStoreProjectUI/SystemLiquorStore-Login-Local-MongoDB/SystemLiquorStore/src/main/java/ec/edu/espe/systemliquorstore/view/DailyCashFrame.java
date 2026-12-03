package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Color;
import java.util.List;
import java.util.Locale;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class DailyCashFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private DefaultTableModel expensesModel;

    public DailyCashFrame() {
        this(ApplicationServices.inMemory());
    }

    public DailyCashFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTable();
        configureWindow();
        dateField.setText(ViewDialogs.today());
        refreshSummaryForDate();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(openCashButton);
    }

    private void configureTable() {
        expensesModel = (DefaultTableModel) expensesTable.getModel();
        expensesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expensesTable.getTableHeader().setReorderingAllowed(false);
    }

    private void openCashForDate() {
        String date = dateField.getText().trim();
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(this, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        try {
            double openingCash = Double.parseDouble(openingCashField.getText().trim());
            if (!ViewDialogs.confirm(this, "¿Abrir caja para " + date + " con " + ViewDialogs.money(openingCash) + "?")) {
                return;
            }
            services.dailyCash().openCash(date, openingCash);
            openingCashField.setText("");
            refreshSummaryForDate();
            ViewDialogs.info(this, "Caja abierta correctamente para la fecha " + date + ".");
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese un monto inicial numérico válido.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void addExpenseForDate() {
        String date = dateField.getText().trim();
        String description = expenseDescriptionField.getText();
        if (!Validation.isText(description)) {
            ViewDialogs.warn(this, "La descripción del gasto es obligatoria.");
            return;
        }
        try {
            double amount = Double.parseDouble(expenseAmountField.getText().trim());
            if (!ViewDialogs.confirm(this, "¿Registrar gasto de " + ViewDialogs.money(amount) + " en la caja del " + date + "?")) {
                return;
            }
            services.dailyCash().addExpense(date, description, amount);
            expenseDescriptionField.setText("");
            expenseAmountField.setText("");
            refreshSummaryForDate();
            ViewDialogs.info(this, "Gasto registrado correctamente.");
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese un monto numérico válido para el gasto.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void recordPhysicalCount() {
        String date = dateField.getText().trim();
        try {
            double counted = Double.parseDouble(countedCashField.getText().trim());
            if (!ViewDialogs.confirm(this, "¿Registrar conteo físico de " + ViewDialogs.money(counted) + " para " + date + "?")) {
                return;
            }
            services.dailyCash().recordCount(date, counted);
            countedCashField.setText("");
            refreshSummaryForDate();
            ViewDialogs.info(this, "Arqueo de caja registrado correctamente.");
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese un monto numérico válido para el efectivo contado.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void refreshSummaryForDate() {
        String date = dateField.getText().trim();
        expensesModel.setRowCount(0);
        DailyCashRecord record = services.dailyCash().findByDate(date);
        if (record == null) {
            statusLabel.setForeground(new Color(180, 35, 24));
            statusLabel.setText("Estado: Caja no abierta para " + date);
            openingSummaryLabel.setText("Efectivo Inicial: USD 0.00");
            cashSalesSummaryLabel.setText("Ventas Contado del Día: " + ViewDialogs.money(services.dailyCash().getCashSalesTotalForDate(date)));
            paymentsSummaryLabel.setText("Abonos Clientes del Día: " + ViewDialogs.money(services.dailyCash().getCustomerPaymentsTotalForDate(date)));
            expensesSummaryLabel.setText("Total Gastos: USD 0.00");
            expectedCashSummaryLabel.setText("Efectivo Esperado: USD 0.00");
            countedCashSummaryLabel.setText("Efectivo Contado: No registrado");
            differenceSummaryLabel.setText("Diferencia de Arqueo: Pendiente");
            return;
        }

        statusLabel.setForeground(new Color(25, 135, 84));
        statusLabel.setText("Estado: Caja ABIERTA (" + record.getDate() + ")");
        double cashSales = services.dailyCash().getCashSalesTotalForDate(date);
        double customerPayments = services.dailyCash().getCustomerPaymentsTotalForDate(date);
        double expected = services.dailyCash().calculateExpectedCash(date);

        openingSummaryLabel.setText("Efectivo Inicial: " + ViewDialogs.money(record.getOpeningCash()));
        cashSalesSummaryLabel.setText("Ventas Contado del Día: " + ViewDialogs.money(cashSales));
        paymentsSummaryLabel.setText("Abonos Clientes del Día: " + ViewDialogs.money(customerPayments));
        expensesSummaryLabel.setText("Total Gastos: " + ViewDialogs.money(record.getTotalExpenses()));
        expectedCashSummaryLabel.setText("Efectivo Esperado: " + ViewDialogs.money(expected));

        if (record.isCashCountRecorded()) {
            double diff = services.dailyCash().calculateDifference(date);
            countedCashSummaryLabel.setText("Efectivo Contado: " + ViewDialogs.money(record.getCountedCash()));
            String tag = diff == 0 ? " (Cuadrado)" : (diff > 0 ? " (Sobrante)" : " (Faltante)");
            differenceSummaryLabel.setText("Diferencia de Arqueo: " + ViewDialogs.money(diff) + tag);
        } else {
            countedCashSummaryLabel.setText("Efectivo Contado: Pendiente de arqueo");
            differenceSummaryLabel.setText("Diferencia de Arqueo: Pendiente");
        }

        List<CashExpense> expenses = record.getExpenses();
        for (int i = 0; i < expenses.size(); i++) {
            CashExpense exp = expenses.get(i);
            expensesModel.addRow(new Object[]{
                i + 1,
                exp.getDescription(),
                String.format(Locale.US, "%.2f", exp.getAmount())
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
        openPanel = new javax.swing.JPanel();
        dateLabel = new javax.swing.JLabel();
        dateField = new javax.swing.JTextField();
        loadDateButton = new javax.swing.JButton();
        openingCashLabel = new javax.swing.JLabel();
        openingCashField = new javax.swing.JTextField();
        openCashButton = new javax.swing.JButton();
        statusLabel = new javax.swing.JLabel();
        operationsPanel = new javax.swing.JPanel();
        expenseDescriptionLabel = new javax.swing.JLabel();
        expenseDescriptionField = new javax.swing.JTextField();
        expenseAmountLabel = new javax.swing.JLabel();
        expenseAmountField = new javax.swing.JTextField();
        addExpenseButton = new javax.swing.JButton();
        countedCashLabel = new javax.swing.JLabel();
        countedCashField = new javax.swing.JTextField();
        recordCountButton = new javax.swing.JButton();
        summaryPanel = new javax.swing.JPanel();
        openingSummaryLabel = new javax.swing.JLabel();
        cashSalesSummaryLabel = new javax.swing.JLabel();
        paymentsSummaryLabel = new javax.swing.JLabel();
        expensesSummaryLabel = new javax.swing.JLabel();
        expectedCashSummaryLabel = new javax.swing.JLabel();
        countedCashSummaryLabel = new javax.swing.JLabel();
        differenceSummaryLabel = new javax.swing.JLabel();
        expensesScrollPane = new javax.swing.JScrollPane();
        expensesTable = new javax.swing.JTable();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Caja Diaria");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Cierre y Arqueo de Caja Diaria (US-006)");

        openPanel.setBackground(new java.awt.Color(255, 255, 255));
        openPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Apertura y Consulta de Caja por Fecha"));

        dateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        dateLabel.setText("Fecha:");

        dateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        loadDateButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        loadDateButton.setText("Consultar");
        loadDateButton.setFocusPainted(false);
        loadDateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loadDateButtonActionPerformed(evt);
            }
        });

        openingCashLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        openingCashLabel.setText("Efectivo Inicial (USD):");

        openingCashField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        openCashButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        openCashButton.setText("Abrir Caja");
        openCashButton.setFocusPainted(false);
        openCashButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                openCashButtonActionPerformed(evt);
            }
        });

        statusLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        statusLabel.setText("Estado de caja");

        javax.swing.GroupLayout openPanelLayout = new javax.swing.GroupLayout(openPanel);
        openPanel.setLayout(openPanelLayout);
        openPanelLayout.setHorizontalGroup(
            openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(openPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(statusLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(openPanelLayout.createSequentialGroup()
                        .addComponent(dateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(loadDateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(22, 22, 22)
                        .addComponent(openingCashLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(openingCashField, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(openCashButton, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        openPanelLayout.setVerticalGroup(
            openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(openPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(openPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dateLabel)
                    .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(loadDateButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(openingCashLabel)
                    .addComponent(openingCashField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(openCashButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(statusLabel)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        operationsPanel.setBackground(new java.awt.Color(255, 255, 255));
        operationsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Gastos Menores y Conteo Físico"));

        expenseDescriptionLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        expenseDescriptionLabel.setText("Descripción Gasto:");

        expenseDescriptionField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        expenseAmountLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        expenseAmountLabel.setText("Monto (USD):");

        expenseAmountField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        addExpenseButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        addExpenseButton.setText("Registrar Gasto");
        addExpenseButton.setFocusPainted(false);
        addExpenseButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addExpenseButtonActionPerformed(evt);
            }
        });

        countedCashLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        countedCashLabel.setText("Efectivo Contado Físicamente (USD):");

        countedCashField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        recordCountButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        recordCountButton.setText("Registrar Conteo Físico");
        recordCountButton.setFocusPainted(false);
        recordCountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recordCountButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout operationsPanelLayout = new javax.swing.GroupLayout(operationsPanel);
        operationsPanel.setLayout(operationsPanelLayout);
        operationsPanelLayout.setHorizontalGroup(
            operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(operationsPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(operationsPanelLayout.createSequentialGroup()
                        .addComponent(expenseDescriptionLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(expenseDescriptionField, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(expenseAmountLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(expenseAmountField, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(addExpenseButton, javax.swing.GroupLayout.DEFAULT_SIZE, 174, Short.MAX_VALUE))
                    .addGroup(operationsPanelLayout.createSequentialGroup()
                        .addComponent(countedCashLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(countedCashField, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(recordCountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        operationsPanelLayout.setVerticalGroup(
            operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(operationsPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(expenseDescriptionLabel)
                    .addComponent(expenseDescriptionField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(expenseAmountLabel)
                    .addComponent(expenseAmountField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addExpenseButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(operationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(countedCashLabel)
                    .addComponent(countedCashField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(recordCountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        summaryPanel.setBackground(new java.awt.Color(255, 255, 255));
        summaryPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Resumen de Movimientos y Cuadre de Caja"));

        openingSummaryLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        openingSummaryLabel.setText("Efectivo Inicial: USD 0.00");

        cashSalesSummaryLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cashSalesSummaryLabel.setText("Ventas Contado del Día: USD 0.00");

        paymentsSummaryLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        paymentsSummaryLabel.setText("Abonos Clientes del Día: USD 0.00");

        expensesSummaryLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        expensesSummaryLabel.setText("Total Gastos: USD 0.00");

        expectedCashSummaryLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        expectedCashSummaryLabel.setText("Efectivo Esperado: USD 0.00");

        countedCashSummaryLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        countedCashSummaryLabel.setText("Efectivo Contado: No registrado");

        differenceSummaryLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        differenceSummaryLabel.setText("Diferencia de Arqueo: Pendiente");

        expensesTable.setModel(new javax.swing.table.DefaultTableModel(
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
        expensesScrollPane.setViewportView(expensesTable);

        javax.swing.GroupLayout summaryPanelLayout = new javax.swing.GroupLayout(summaryPanel);
        summaryPanel.setLayout(summaryPanelLayout);
        summaryPanelLayout.setHorizontalGroup(
            summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(summaryPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(openingSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(cashSalesSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(paymentsSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(expensesSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(expectedCashSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(countedCashSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(differenceSummaryLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addComponent(expensesScrollPane)
                .addGap(12, 12, 12))
        );
        summaryPanelLayout.setVerticalGroup(
            summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(summaryPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(summaryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(expensesScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(summaryPanelLayout.createSequentialGroup()
                        .addComponent(openingSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(cashSalesSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(paymentsSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(expensesSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(expectedCashSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(countedCashSummaryLabel)
                        .addGap(6, 6, 6)
                        .addComponent(differenceSummaryLabel)))
                .addContainerGap(12, Short.MAX_VALUE))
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
                    .addComponent(openPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(operationsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(summaryPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(openPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(operationsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(summaryPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void loadDateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loadDateButtonActionPerformed
        refreshSummaryForDate();
    }//GEN-LAST:event_loadDateButtonActionPerformed

    private void openCashButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_openCashButtonActionPerformed
        openCashForDate();
    }//GEN-LAST:event_openCashButtonActionPerformed

    private void addExpenseButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addExpenseButtonActionPerformed
        addExpenseForDate();
    }//GEN-LAST:event_addExpenseButtonActionPerformed

    private void recordCountButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recordCountButtonActionPerformed
        recordPhysicalCount();
    }//GEN-LAST:event_recordCountButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DailyCashFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addExpenseButton;
    private javax.swing.JButton backButton;
    private javax.swing.JLabel cashSalesSummaryLabel;
    private javax.swing.JTextField countedCashField;
    private javax.swing.JLabel countedCashLabel;
    private javax.swing.JLabel countedCashSummaryLabel;
    private javax.swing.JTextField dateField;
    private javax.swing.JLabel dateLabel;
    private javax.swing.JLabel differenceSummaryLabel;
    private javax.swing.JLabel expectedCashSummaryLabel;
    private javax.swing.JTextField expenseAmountField;
    private javax.swing.JLabel expenseAmountLabel;
    private javax.swing.JTextField expenseDescriptionField;
    private javax.swing.JLabel expenseDescriptionLabel;
    private javax.swing.JScrollPane expensesScrollPane;
    private javax.swing.JLabel expensesSummaryLabel;
    private javax.swing.JTable expensesTable;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JButton loadDateButton;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JButton openCashButton;
    private javax.swing.JPanel openPanel;
    private javax.swing.JTextField openingCashField;
    private javax.swing.JLabel openingCashLabel;
    private javax.swing.JLabel openingSummaryLabel;
    private javax.swing.JPanel operationsPanel;
    private javax.swing.JLabel paymentsSummaryLabel;
    private javax.swing.JButton recordCountButton;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JPanel summaryPanel;
    // End of variables declaration//GEN-END:variables
}
