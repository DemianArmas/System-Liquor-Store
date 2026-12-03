package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.ReportService.BestSellerRow;
import ec.edu.espe.systemliquorstore.service.ReportService.PeriodSummary;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ReportFrame extends javax.swing.JFrame {

    private final ApplicationServices services;
    private DefaultTableModel bestSellersModel;

    public ReportFrame() {
        this(ApplicationServices.inMemory());
    }

    public ReportFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTable();
        configureWindow();
        LocalDate today = LocalDate.now();
        startDateField.setText(today.withDayOfMonth(1).toString());
        endDateField.setText(today.toString());
        exportDirField.setText("reports");
        refreshReports();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(refreshReportButton);
    }

    private void configureTable() {
        bestSellersModel = (DefaultTableModel) bestSellersTable.getModel();
        bestSellersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bestSellersTable.getTableHeader().setReorderingAllowed(false);
    }

    private void refreshReports() {
        String start = startDateField.getText().trim();
        String end = endDateField.getText().trim();
        try {
            PeriodSummary summary = services.reports().summarizePeriod(start, end);
            salesCountLabel.setText("Ventas Completadas: " + summary.salesCount());
            totalSalesLabel.setText("Ingresos Netos: " + ViewDialogs.money(summary.totalSales()));
            grossProfitLabel.setText("Ganancia Bruta: " + ViewDialogs.money(summary.totalGrossProfit()));
            marginLabel.setText("Margen Promedio: " + String.format(Locale.US, "%.2f%%", summary.averageMarginPercentage()));

            bestSellersModel.setRowCount(0);
            List<BestSellerRow> rows = services.reports().getBestSellers(start, end);
            for (int i = 0; i < rows.size(); i++) {
                BestSellerRow row = rows.get(i);
                bestSellersModel.addRow(new Object[]{
                    i + 1,
                    row.productCode(),
                    row.productName(),
                    row.unitsSold(),
                    String.format(Locale.US, "%.2f", row.totalRevenue()),
                    String.format(Locale.US, "%.2f", row.totalGrossProfit())
                });
            }
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void chooseExportDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setCurrentDirectory(new File("."));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            exportDirField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void exportInventoryCsv() {
        try {
            Path file = services.reports().exportInventoryCsv(exportDirField.getText().trim());
            ViewDialogs.info(this, "Inventario exportado en:\n" + file);
        } catch (IOException | IllegalArgumentException exception) {
            ViewDialogs.warn(this, "No se pudo exportar el inventario: " + exception.getMessage());
        }
    }

    private void exportSalesCsv() {
        try {
            Path file = services.reports().exportSalesCsv(
                    exportDirField.getText().trim(),
                    startDateField.getText().trim(),
                    endDateField.getText().trim());
            ViewDialogs.info(this, "Ventas exportadas en:\n" + file);
        } catch (IOException | IllegalArgumentException exception) {
            ViewDialogs.warn(this, "No se pudo exportar las ventas: " + exception.getMessage());
        }
    }

    private void exportBalancesCsv() {
        try {
            Path file = services.reports().exportCustomerBalancesCsv(exportDirField.getText().trim());
            ViewDialogs.info(this, "Saldos de clientes exportados en:\n" + file);
        } catch (IOException | IllegalArgumentException exception) {
            ViewDialogs.warn(this, "No se pudo exportar los saldos: " + exception.getMessage());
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
        filterPanel = new javax.swing.JPanel();
        startDateLabel = new javax.swing.JLabel();
        startDateField = new javax.swing.JTextField();
        endDateLabel = new javax.swing.JLabel();
        endDateField = new javax.swing.JTextField();
        refreshReportButton = new javax.swing.JButton();
        salesCountLabel = new javax.swing.JLabel();
        totalSalesLabel = new javax.swing.JLabel();
        grossProfitLabel = new javax.swing.JLabel();
        marginLabel = new javax.swing.JLabel();
        bestSellersPanel = new javax.swing.JPanel();
        bestSellersScrollPane = new javax.swing.JScrollPane();
        bestSellersTable = new javax.swing.JTable();
        exportPanel = new javax.swing.JPanel();
        exportDirLabel = new javax.swing.JLabel();
        exportDirField = new javax.swing.JTextField();
        chooseDirButton = new javax.swing.JButton();
        exportInventoryButton = new javax.swing.JButton();
        exportSalesButton = new javax.swing.JButton();
        exportBalancesButton = new javax.swing.JButton();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Reportes y CSV");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Reportes Financieros, Top Productos y Exportación CSV (US-007 / US-009)");

        filterPanel.setBackground(new java.awt.Color(255, 255, 255));
        filterPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Filtro por Período y Resumen de Rentabilidad (US-007)"));

        startDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        startDateLabel.setText("Fecha Inicio:");

        startDateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        endDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        endDateLabel.setText("Fecha Fin:");

        endDateField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        refreshReportButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        refreshReportButton.setText("Actualizar Reportes");
        refreshReportButton.setFocusPainted(false);
        refreshReportButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshReportButtonActionPerformed(evt);
            }
        });

        salesCountLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        salesCountLabel.setText("Ventas Completadas: 0");

        totalSalesLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        totalSalesLabel.setText("Ingresos Netos: USD 0.00");

        grossProfitLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        grossProfitLabel.setForeground(new java.awt.Color(25, 135, 84));
        grossProfitLabel.setText("Ganancia Bruta: USD 0.00");

        marginLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        marginLabel.setText("Margen Promedio: 0.00%");

        javax.swing.GroupLayout filterPanelLayout = new javax.swing.GroupLayout(filterPanel);
        filterPanel.setLayout(filterPanelLayout);
        filterPanelLayout.setHorizontalGroup(
            filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(filterPanelLayout.createSequentialGroup()
                        .addComponent(startDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(startDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(endDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(endDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(refreshReportButton, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(filterPanelLayout.createSequentialGroup()
                        .addComponent(salesCountLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(totalSalesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(grossProfitLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(marginLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        filterPanelLayout.setVerticalGroup(
            filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(startDateLabel)
                    .addComponent(startDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(endDateLabel)
                    .addComponent(endDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(refreshReportButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(filterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(salesCountLabel)
                    .addComponent(totalSalesLabel)
                    .addComponent(grossProfitLabel)
                    .addComponent(marginLabel))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        bestSellersPanel.setBackground(new java.awt.Color(255, 255, 255));
        bestSellersPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Productos Más Vendidos del Período (US-009)"));

        bestSellersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ranking", "Código", "Producto", "Unidades Vendidas", "Ingresos Netos (USD)", "Ganancia Bruta (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        bestSellersScrollPane.setViewportView(bestSellersTable);

        javax.swing.GroupLayout bestSellersPanelLayout = new javax.swing.GroupLayout(bestSellersPanel);
        bestSellersPanel.setLayout(bestSellersPanelLayout);
        bestSellersPanelLayout.setHorizontalGroup(
            bestSellersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bestSellersPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(bestSellersScrollPane)
                .addGap(12, 12, 12))
        );
        bestSellersPanelLayout.setVerticalGroup(
            bestSellersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bestSellersPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(bestSellersScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        exportPanel.setBackground(new java.awt.Color(255, 255, 255));
        exportPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Exportación de Reportes CSV"));

        exportDirLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        exportDirLabel.setText("Carpeta Destino:");

        exportDirField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        chooseDirButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chooseDirButton.setText("Examinar...");
        chooseDirButton.setFocusPainted(false);
        chooseDirButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseDirButtonActionPerformed(evt);
            }
        });

        exportInventoryButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        exportInventoryButton.setText("Exportar Inventario CSV");
        exportInventoryButton.setFocusPainted(false);
        exportInventoryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportInventoryButtonActionPerformed(evt);
            }
        });

        exportSalesButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        exportSalesButton.setText("Exportar Ventas CSV");
        exportSalesButton.setFocusPainted(false);
        exportSalesButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportSalesButtonActionPerformed(evt);
            }
        });

        exportBalancesButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        exportBalancesButton.setText("Exportar Saldos Clientes CSV");
        exportBalancesButton.setFocusPainted(false);
        exportBalancesButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportBalancesButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout exportPanelLayout = new javax.swing.GroupLayout(exportPanel);
        exportPanel.setLayout(exportPanelLayout);
        exportPanelLayout.setHorizontalGroup(
            exportPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(exportPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(exportPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(exportPanelLayout.createSequentialGroup()
                        .addComponent(exportDirLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(exportDirField)
                        .addGap(10, 10, 10)
                        .addComponent(chooseDirButton, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(exportPanelLayout.createSequentialGroup()
                        .addComponent(exportInventoryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(exportSalesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(exportBalancesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        exportPanelLayout.setVerticalGroup(
            exportPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(exportPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(exportPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(exportDirLabel)
                    .addComponent(exportDirField, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chooseDirButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(exportPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(exportInventoryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(exportSalesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(exportBalancesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                    .addComponent(filterPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bestSellersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(exportPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(filterPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(bestSellersPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(exportPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void refreshReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshReportButtonActionPerformed
        refreshReports();
    }//GEN-LAST:event_refreshReportButtonActionPerformed

    private void chooseDirButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseDirButtonActionPerformed
        chooseExportDirectory();
    }//GEN-LAST:event_chooseDirButtonActionPerformed

    private void exportInventoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportInventoryButtonActionPerformed
        exportInventoryCsv();
    }//GEN-LAST:event_exportInventoryButtonActionPerformed

    private void exportSalesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportSalesButtonActionPerformed
        exportSalesCsv();
    }//GEN-LAST:event_exportSalesButtonActionPerformed

    private void exportBalancesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportBalancesButtonActionPerformed
        exportBalancesCsv();
    }//GEN-LAST:event_exportBalancesButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReportFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JPanel bestSellersPanel;
    private javax.swing.JScrollPane bestSellersScrollPane;
    private javax.swing.JTable bestSellersTable;
    private javax.swing.JButton chooseDirButton;
    private javax.swing.JTextField endDateField;
    private javax.swing.JLabel endDateLabel;
    private javax.swing.JButton exportBalancesButton;
    private javax.swing.JTextField exportDirField;
    private javax.swing.JLabel exportDirLabel;
    private javax.swing.JButton exportInventoryButton;
    private javax.swing.JPanel exportPanel;
    private javax.swing.JButton exportSalesButton;
    private javax.swing.JPanel filterPanel;
    private javax.swing.JLabel grossProfitLabel;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JLabel marginLabel;
    private javax.swing.JButton refreshReportButton;
    private javax.swing.JLabel salesCountLabel;
    private javax.swing.JTextField startDateField;
    private javax.swing.JLabel startDateLabel;
    private javax.swing.JLabel totalSalesLabel;
    // End of variables declaration//GEN-END:variables
}
