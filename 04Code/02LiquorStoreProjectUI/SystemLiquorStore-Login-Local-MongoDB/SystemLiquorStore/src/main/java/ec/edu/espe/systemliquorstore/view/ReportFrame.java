package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.ReportFrameController;
import ec.edu.espe.systemliquorstore.port.ReportView;
import ec.edu.espe.systemliquorstore.ui.CalendarInput;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.ComponentStyles;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.TableSorting;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ReportFrame extends javax.swing.JFrame implements ReportView {

    private final ReportFrameController controller;
    private JComboBox<String> cmbPdfType;

    public ReportFrame() {
        this(new ReportFrameController());
    }

    public ReportFrame(ReportFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureTable();
        configureLayout();
        configureWindow();
        controller.initialize(this);
    }

    public String startDate() {
        return txtStartDate.getText();
    }

    public String endDate() {
        return txtEndDate.getText();
    }

    public String exportDirectory() {
        return txtExportDir.getText();
    }

    public void setPeriod(String start, String end) {
        txtStartDate.setText(start);
        txtEndDate.setText(end);
    }

    public void setExportDirectory(String directory) {
        txtExportDir.setText(directory);
    }

    public void addPdfType(String label) {
        cmbPdfType.addItem(label);
    }

    public int selectedPdfIndex() {
        return cmbPdfType.getSelectedIndex();
    }

    public void showSummary(int salesCount, String revenue, String profit, String margin) {
        lblSalesCount.setText("Completed sales: " + salesCount);
        lblTotalSales.setText("Net revenue: " + revenue);
        lblGrossProfit.setText("Gross profit: " + profit);
        lblMargin.setText("Average margin: " + margin);
    }

    public void clearBestSellers() {
        ((DefaultTableModel) tblBestSellers.getModel()).setRowCount(0);
    }

    public void addBestSeller(int position, String code, String name, int units, String revenue,
            String profit) {
        ((DefaultTableModel) tblBestSellers.getModel()).addRow(new Object[]{
                position, code, name, units, revenue, profit});
    }

    private void configureWindow() {
        CalendarInput.install(txtStartDate);
        CalendarInput.install(txtEndDate);
        InputHints.install(txtExportDir, "Destination folder", "Enter a folder or select Browse.");
        TableSorting.install(tblBestSellers, 0, 3, 4, 5);
        InputHints.describe(btnRefreshReportButton, "Refresh this period's summary.");
        InputHints.describe(btnChooseDirButton, "Select an export folder.");
        InputHints.describe(btnExportInventoryButton, "Save and open the inventory CSV.");
        InputHints.describe(btnExportSalesButton, "Save and open the sales CSV.");
        InputHints.describe(btnExportBalancesButton, "Save and open customer balances.");
        InputHints.describe(btnBackButton, "Return to the main menu.");
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnRefreshReportButton);
    }

    private void configureTable() {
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
        lblHeader.setText("Reports and exports");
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

        JPanel metrics = ComponentStyles.metricRow(ink, lblSalesCount, lblTotalSales, lblGrossProfit, lblMargin);

        JPanel filters = new JPanel(new BorderLayout(0, 8));
        filters.setOpaque(false);
        filters.add(dates, BorderLayout.NORTH);
        filters.add(metrics, BorderLayout.CENTER);

        cmbPdfType = new JComboBox<>();
        JLabel pdfLabel = new JLabel("PDF report");
        pdfLabel.setLabelFor(cmbPdfType);
        JButton pdfButton = new JButton("Export PDF");
        InputHints.describe(pdfButton, "Save and open the selected report.");
        pdfButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        pdfButton.setBackground(teal);
        pdfButton.setForeground(Color.WHITE);
        pdfButton.setOpaque(true);
        pdfButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(teal.darker()), BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        pdfButton.setFont(pdfButton.getFont().deriveFont(Font.BOLD));
        pdfButton.addActionListener(event -> controller.exportSelectedPdf());

        lblExportDir.setText("Folder");
        txtExportDir.setColumns(30);
        JLabel tableTitle = new JLabel("Best-selling products");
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
        export.setBorder(BorderFactory.createTitledBorder("Export records"));
        export.add(ComponentStyles.actionRow(lblExportDir, txtExportDir, btnChooseDirButton));
        export.add(ComponentStyles.actionRow(pdfLabel, cmbPdfType, pdfButton));
        btnExportInventoryButton.setText("Inventory CSV");
        btnExportSalesButton.setText("Sales CSV");
        btnExportBalancesButton.setText("Customer balances CSV");
        export.add(ComponentStyles.actionRow(btnExportInventoryButton, btnExportSalesButton, btnExportBalancesButton));

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.add(export, BorderLayout.CENTER);
        JPanel navigation = ComponentStyles.actionRow(btnBackButton);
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
        setTitle("Licorería El Gato - Reports and exports");
        setResizable(true);
        pack();
        setMinimumSize(getPreferredSize());
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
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
        setTitle("Licorería El Gato - Reports and exports");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeader.setText("Sales reports and exports");

        pnlFilter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFilter.setBorder(javax.swing.BorderFactory.createTitledBorder("Date range"));

        lblStartDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblStartDate.setText("Start (YYYY-MM-DD):");

        txtStartDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblEndDate.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblEndDate.setText("End (YYYY-MM-DD):");

        txtEndDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnRefreshReportButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRefreshReportButton.setText("Refresh report");
        btnRefreshReportButton.setFocusPainted(false);
        btnRefreshReportButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshReportButtonActionPerformed(evt);
            }
        });

        lblSalesCount.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSalesCount.setText("Completed sales: 0");

        lblTotalSales.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTotalSales.setText("Net revenue: USD 0.00");

        lblGrossProfit.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblGrossProfit.setText("Gross profit: USD 0.00");

        lblMargin.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMargin.setText("Average margin: 0.00%");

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
        pnlBestSellers.setBorder(javax.swing.BorderFactory.createTitledBorder("Best-selling products"));

        tblBestSellers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Code", "Product", "Units", "Revenue (USD)", "Profit (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBestSellers.setRowHeight(24);
        scrBestSellers.setViewportView(tblBestSellers);

        javax.swing.GroupLayout pnlBestSellersLayout = new javax.swing.GroupLayout(pnlBestSellers);
        pnlBestSellers.setLayout(pnlBestSellersLayout);
        pnlBestSellersLayout.setHorizontalGroup(
            pnlBestSellersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlBestSellersLayout.setVerticalGroup(
            pnlBestSellersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrBestSellers, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pnlExport.setBackground(new java.awt.Color(255, 255, 255));
        pnlExport.setBorder(javax.swing.BorderFactory.createTitledBorder("Export CSV reports"));

        lblExportDir.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblExportDir.setText("Destination folder:");

        txtExportDir.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnChooseDirButton.setText("Browse...");
        btnChooseDirButton.setFocusPainted(false);
        btnChooseDirButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseDirButtonActionPerformed(evt);
            }
        });

        btnExportInventoryButton.setText("Export inventory CSV");
        btnExportInventoryButton.setFocusPainted(false);
        btnExportInventoryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportInventoryButtonActionPerformed(evt);
            }
        });

        btnExportSalesButton.setText("Export sales CSV");
        btnExportSalesButton.setFocusPainted(false);
        btnExportSalesButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportSalesButtonActionPerformed(evt);
            }
        });

        btnExportBalancesButton.setText("Export customer balances CSV");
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

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnBackButton.setText("Back to menu");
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
    }//GEN-END:initComponents

    private void refreshReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshReportButtonActionPerformed
        controller.refresh();
    }//GEN-LAST:event_refreshReportButtonActionPerformed

    private void chooseDirButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseDirButtonActionPerformed
        controller.chooseExportDirectoryForm();
    }//GEN-LAST:event_chooseDirButtonActionPerformed

    private void exportInventoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportInventoryButtonActionPerformed
        controller.exportInventoryForm();
    }//GEN-LAST:event_exportInventoryButtonActionPerformed

    private void exportSalesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportSalesButtonActionPerformed
        controller.exportSalesForm();
    }//GEN-LAST:event_exportSalesButtonActionPerformed

    private void exportBalancesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportBalancesButtonActionPerformed
        controller.exportBalancesForm();
    }//GEN-LAST:event_exportBalancesButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        controller.returnToMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    //GEN-BEGIN:variables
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
    //GEN-END:variables
}
