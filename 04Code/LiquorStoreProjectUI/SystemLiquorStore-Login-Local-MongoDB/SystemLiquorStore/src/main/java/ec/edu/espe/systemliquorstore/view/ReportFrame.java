package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.controller.ReportFrameController;
import ec.edu.espe.systemliquorstore.service.ReportService.PdfType;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ReportFrame extends javax.swing.JFrame {
    public enum MenuExport { INVENTORY_CSV, SALES_CSV, BALANCES_CSV, PERIOD_PDF }

    private final ApplicationServices services;
    private final ReportFrameController actionController;

    public ReportFrame() {
        this(ApplicationServices.inMemory());
    }

    public ReportFrame(ApplicationServices services) {
        this.services = services;
        this.actionController = new ReportFrameController(services);
        initComponents();
        CompanyIcon.apply(this);
        configureTable();
        configureLayout();
        configureWindow();
        actionController.bind(this, txtStartDate, txtEndDate, lblSalesCount, lblTotalSales, lblGrossProfit, lblMargin, tblBestSellers);
        actionController.initialize(txtExportDir);
    }

    public void exportFromMenu(MenuExport export) {
        String directory = actionController.chooseExportDirectory(this);
        if (directory == null) return;
        txtExportDir.setText(directory);
        String start = txtStartDate.getText().trim();
        String end = txtEndDate.getText().trim();
        switch (export) {
            case INVENTORY_CSV -> actionController.exportInventory(this, directory);
            case SALES_CSV -> actionController.exportSales(this, directory, start, end);
            case BALANCES_CSV -> actionController.exportBalances(this, directory);
            case PERIOD_PDF -> actionController.exportPdf(this, PdfType.PERIOD, directory, start, end);
        }
    }

    private void configureWindow() {
        CalendarInput.install(txtStartDate);
        CalendarInput.install(txtEndDate);
        InputHints.install(txtExportDir, "Carpeta de destino", "Escribe una carpeta de destino o selecciónala con Examinar.");
        TableSorting.install(tblBestSellers, 0, 3, 4, 5);
        InputHints.describe(btnRefreshReportButton, "Actualiza el resumen con el rango de fechas seleccionado.");
        InputHints.describe(btnChooseDirButton, "Selecciona la carpeta donde se guardarán los reportes.");
        InputHints.describe(btnExportInventoryButton, "Guarda y abre el CSV de inventario.");
        InputHints.describe(btnExportSalesButton, "Guarda y abre el CSV de ventas del período.");
        InputHints.describe(btnExportBalancesButton, "Guarda y abre el CSV de saldos pendientes.");
        InputHints.describe(btnBackButton, "Regresa al menú principal.");
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnRefreshReportButton);
    }

    private void configureTable() {
        tblBestSellers.setModel(new DefaultTableModel(
                new String[]{"#", "Código", "Producto", "Unidades", "Ingresos (USD)", "Ganancia (USD)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblBestSellers.setRowHeight(28);
        tblBestSellers.setShowVerticalLines(false);
        tblBestSellers.getColumnModel().getColumn(0).setMaxWidth(44);
        tblBestSellers.getColumnModel().getColumn(2).setPreferredWidth(220);
        tblBestSellers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBestSellers.getTableHeader().setReorderingAllowed(false);
    }

    private void configureLayout() {
        Color ink = new Color(20, 41, 59);
        Color teal = new Color(10, 102, 91);
        Color canvas = new Color(239, 244, 248);
        lblHeader.setText("Reportes y exportación");
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(ink);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        txtStartDate.setColumns(10);
        txtEndDate.setColumns(10);
        JPanel dates = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        dates.setOpaque(false);
        dates.add(lblStartDate);
        dates.add(txtStartDate);
        dates.add(lblEndDate);
        dates.add(txtEndDate);
        dates.add(btnRefreshReportButton);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 8, 0));
        metrics.setOpaque(false);
        for (JLabel label : List.of(lblSalesCount, lblTotalSales, lblGrossProfit, lblMargin)) {
            label.setOpaque(true);
            label.setBackground(Color.WHITE);
            label.setForeground(ink);
            label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            metrics.add(label);
        }

        JPanel filters = new JPanel(new BorderLayout(0, 8));
        filters.setOpaque(false);
        filters.add(dates, BorderLayout.NORTH);
        filters.add(metrics, BorderLayout.CENTER);

        JComboBox<PdfType> pdfType = new JComboBox<>(PdfType.values());
        JLabel pdfLabel = new JLabel("Reporte PDF");
        pdfLabel.setLabelFor(pdfType);
        JButton pdfButton = new JButton("Exportar PDF");
        InputHints.describe(pdfButton, "Guarda y abre el PDF del reporte seleccionado.");
        pdfButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        pdfButton.setBackground(teal);
        pdfButton.setForeground(Color.WHITE);
        pdfButton.setOpaque(true);
        pdfButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(teal.darker()), BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        pdfButton.setFont(pdfButton.getFont().deriveFont(Font.BOLD));
        pdfButton.addActionListener(event -> actionController.exportPdf(this, (PdfType) pdfType.getSelectedItem(),
                txtExportDir.getText().trim(), txtStartDate.getText().trim(), txtEndDate.getText().trim()));

        lblExportDir.setText("Carpeta");
        txtExportDir.setColumns(30);
        JLabel tableTitle = new JLabel("Productos más vendidos");
        tableTitle.setFont(tableTitle.getFont().deriveFont(Font.BOLD, 15f));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));
        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);
        table.add(tableTitle, BorderLayout.NORTH);
        table.add(scrBestSellers, BorderLayout.CENTER);
        scrBestSellers.setPreferredSize(new Dimension(790, 210));
        scrBestSellers.getViewport().setBackground(Color.WHITE);

        JPanel export = new JPanel(new GridLayout(3, 1));
        export.setBackground(Color.WHITE);
        export.setBorder(BorderFactory.createTitledBorder("Exportar registros"));
        export.add(actionRow(lblExportDir, txtExportDir, btnChooseDirButton));
        export.add(actionRow(pdfLabel, pdfType, pdfButton));
        btnExportInventoryButton.setText("Inventario CSV");
        btnExportSalesButton.setText("Ventas CSV");
        btnExportBalancesButton.setText("Saldos de clientes CSV");
        export.add(actionRow(btnExportInventoryButton, btnExportSalesButton, btnExportBalancesButton));

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.add(export, BorderLayout.CENTER);
        JPanel navigation = actionRow(btnBackButton);
        navigation.setOpaque(false);
        footer.add(navigation, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(canvas);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        content.add(filters, BorderLayout.NORTH);
        content.add(table, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        JPanel root = new JPanel(new BorderLayout());
        root.add(lblHeader, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        setTitle("Licorería El Gato - Reportes y exportación");
        setResizable(true);
        pack();
        setMinimumSize(getPreferredSize());
    }

    private JPanel actionRow(java.awt.Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        row.setOpaque(false);
        for (var component : components) {
            row.add(component);
        }
        return row;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        lblStartDate = new javax.swing.JLabel();
        txtStartDate = new javax.swing.JTextField();
        lblEndDate = new javax.swing.JLabel();
        txtEndDate = new javax.swing.JTextField();
        btnRefreshReportButton = new javax.swing.JButton();
        lblSalesCount = new javax.swing.JLabel();
        lblTotalSales = new javax.swing.JLabel();
        lblGrossProfit = new javax.swing.JLabel();
        lblMargin = new javax.swing.JLabel();
        pnlBestSellers = new javax.swing.JPanel();
        scrBestSellers = new javax.swing.JScrollPane();
        tblBestSellers = new javax.swing.JTable();
        pnlExport = new javax.swing.JPanel();
        lblExportDir = new javax.swing.JLabel();
        txtExportDir = new javax.swing.JTextField();
        btnChooseDirButton = new javax.swing.JButton();
        btnExportInventoryButton = new javax.swing.JButton();
        btnExportSalesButton = new javax.swing.JButton();
        btnExportBalancesButton = new javax.swing.JButton();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Reportes y CSV");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Reportes Financieros, Top Productos y Exportación CSV");

        pnlFilter.setBackground(new java.awt.Color(255, 255, 255));

        lblStartDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStartDate.setText("Fecha Inicio:");

        txtStartDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblEndDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEndDate.setText("Fecha Fin:");

        txtEndDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnRefreshReportButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefreshReportButton.setText("Actualizar Reportes");
        btnRefreshReportButton.setFocusPainted(false);
        btnRefreshReportButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshReportButtonActionPerformed(evt);
            }
        });

        lblSalesCount.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSalesCount.setText("Ventas Completadas: 0");

        lblTotalSales.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTotalSales.setText("Ingresos Netos: USD 0.00");

        lblGrossProfit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblGrossProfit.setForeground(new java.awt.Color(25, 135, 84));
        lblGrossProfit.setText("Ganancia Bruta: USD 0.00");

        lblMargin.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMargin.setText("Margen Promedio: 0.00%");

        javax.swing.GroupLayout pnlFilterLayout = new javax.swing.GroupLayout(pnlFilter);
        pnlFilter.setLayout(pnlFilterLayout);
        pnlFilterLayout.setHorizontalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblStartDate)
            .addComponent(txtStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblEndDate)
            .addComponent(txtEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnRefreshReportButton)
            .addComponent(lblSalesCount)
            .addComponent(lblTotalSales)
            .addComponent(lblGrossProfit)
            .addComponent(lblMargin)
        );
        pnlFilterLayout.setVerticalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addComponent(lblStartDate)
                .addGap(6, 6, 6)
                .addComponent(txtStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblEndDate)
                .addGap(6, 6, 6)
                .addComponent(txtEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnRefreshReportButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblSalesCount)
                .addGap(6, 6, 6)
                .addComponent(lblTotalSales)
                .addGap(6, 6, 6)
                .addComponent(lblGrossProfit)
                .addGap(6, 6, 6)
                .addComponent(lblMargin))
        );

        pnlBestSellers.setBackground(new java.awt.Color(255, 255, 255));

        scrBestSellers.setViewportView(tblBestSellers);

        javax.swing.GroupLayout pnlBestSellersLayout = new javax.swing.GroupLayout(pnlBestSellers);
        pnlBestSellers.setLayout(pnlBestSellersLayout);
        pnlBestSellersLayout.setHorizontalGroup(
            pnlBestSellersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlBestSellersLayout.setVerticalGroup(
            pnlBestSellersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pnlExport.setBackground(new java.awt.Color(255, 255, 255));

        lblExportDir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblExportDir.setText("Carpeta Destino:");

        txtExportDir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtExportDir.setText("reports");

        btnChooseDirButton.setText("Examinar...");
        btnChooseDirButton.setFocusPainted(false);
        btnChooseDirButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseDirButtonActionPerformed(evt);
            }
        });

        btnExportInventoryButton.setText("Exportar Inventario CSV");
        btnExportInventoryButton.setFocusPainted(false);
        btnExportInventoryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportInventoryButtonActionPerformed(evt);
            }
        });

        btnExportSalesButton.setText("Exportar Ventas CSV");
        btnExportSalesButton.setFocusPainted(false);
        btnExportSalesButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportSalesButtonActionPerformed(evt);
            }
        });

        btnExportBalancesButton.setText("Exportar Saldos Clientes CSV");
        btnExportBalancesButton.setFocusPainted(false);
        btnExportBalancesButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportBalancesButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlExportLayout = new javax.swing.GroupLayout(pnlExport);
        pnlExport.setLayout(pnlExportLayout);
        pnlExportLayout.setHorizontalGroup(
            pnlExportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblExportDir)
            .addComponent(txtExportDir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnChooseDirButton)
            .addComponent(btnExportInventoryButton)
            .addComponent(btnExportSalesButton)
            .addComponent(btnExportBalancesButton)
        );
        pnlExportLayout.setVerticalGroup(
            pnlExportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlExportLayout.createSequentialGroup()
                .addComponent(lblExportDir)
                .addGap(6, 6, 6)
                .addComponent(txtExportDir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnChooseDirButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnExportInventoryButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnExportSalesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnExportBalancesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnBackButton.setText("Volver al Menú");
        btnBackButton.setFocusPainted(false);
        btnBackButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlMainPanelLayout = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(pnlMainPanelLayout);
        pnlMainPanelLayout.setHorizontalGroup(
            pnlMainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblHeader)
            .addComponent(pnlFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnBackButton)
        );
        pnlMainPanelLayout.setVerticalGroup(
            pnlMainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainPanelLayout.createSequentialGroup()
                .addComponent(lblHeader)
                .addGap(6, 6, 6)
                .addComponent(pnlFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(pnlBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(pnlExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 620, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void refreshReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshReportButtonActionPerformed
        actionController.refresh();
    }//GEN-LAST:event_refreshReportButtonActionPerformed

    private void chooseDirButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseDirButtonActionPerformed
        String directory = actionController.chooseExportDirectory(this);
        if (directory != null) txtExportDir.setText(directory);
    }//GEN-LAST:event_chooseDirButtonActionPerformed

    private void exportInventoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportInventoryButtonActionPerformed
        actionController.exportInventory(this, txtExportDir.getText().trim());
    }//GEN-LAST:event_exportInventoryButtonActionPerformed

    private void exportSalesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportSalesButtonActionPerformed
        actionController.exportSales(this, txtExportDir.getText().trim(), txtStartDate.getText().trim(), txtEndDate.getText().trim());
    }//GEN-LAST:event_exportSalesButtonActionPerformed

    private void exportBalancesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportBalancesButtonActionPerformed
        actionController.exportBalances(this, txtExportDir.getText().trim());
    }//GEN-LAST:event_exportBalancesButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        new ec.edu.espe.systemliquorstore.controller.MainMenuController(services).returnToMenu(this);
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReportFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnChooseDirButton;
    private javax.swing.JButton btnExportBalancesButton;
    private javax.swing.JButton btnExportInventoryButton;
    private javax.swing.JButton btnExportSalesButton;
    private javax.swing.JButton btnRefreshReportButton;
    private javax.swing.JLabel lblEndDate;
    private javax.swing.JLabel lblExportDir;
    private javax.swing.JLabel lblGrossProfit;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblMargin;
    private javax.swing.JLabel lblSalesCount;
    private javax.swing.JLabel lblStartDate;
    private javax.swing.JLabel lblTotalSales;
    private javax.swing.JPanel pnlBestSellers;
    private javax.swing.JPanel pnlExport;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JScrollPane scrBestSellers;
    private javax.swing.JTable tblBestSellers;
    private javax.swing.JTextField txtEndDate;
    private javax.swing.JTextField txtExportDir;
    private javax.swing.JTextField txtStartDate;
    // End of variables declaration//GEN-END:variables
}


