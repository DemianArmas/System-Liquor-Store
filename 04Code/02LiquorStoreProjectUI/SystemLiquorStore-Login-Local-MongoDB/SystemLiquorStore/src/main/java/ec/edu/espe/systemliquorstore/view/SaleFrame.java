package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.SaleFrameController;
import ec.edu.espe.systemliquorstore.port.SaleView;
import ec.edu.espe.systemliquorstore.ui.CalendarInput;
import ec.edu.espe.systemliquorstore.ui.ComboSelection;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.ComponentStyles;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.RecordActions;
import ec.edu.espe.systemliquorstore.ui.SalesHistoryView;
import ec.edu.espe.systemliquorstore.ui.TableSorting;
import java.awt.Color;
import javax.swing.table.DefaultTableModel;

public class SaleFrame extends javax.swing.JFrame implements SaleView {

    private final SaleFrameController controller;
    private DefaultTableModel cartModel;

    public SaleFrame() {
        this(new SaleFrameController());
    }

    public SaleFrame(SaleFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureSaleLayout();
        configureTables();
        configureWindow();
        SalesHistoryView history = new SalesHistoryView(txtSearchDate, tblSales, tblSaleDetails, txaSaleSummary,
                btnSearchDate, btnClearSearch, btnInvoiceSelected, btnDeleteSelectedSale);
        controller.initialize(this, history);
    }

    public String date() {
        return txtDate.getText();
    }

    public String birthDate() {
        return txtBirthDate.getText();
    }

    public String quantity() {
        return txtQuantity.getText();
    }

    public String discount() {
        return txtDiscount.getText();
    }

    public void setDate(String date) {
        txtDate.setText(date);
    }

    public void resetDiscount() {
        txtDiscount.setText("0");
    }

    public void clearBirthDate() {
        txtBirthDate.setText("");
    }

    public void clearQuantity() {
        txtQuantity.setText("");
    }

    public String selectedProductCode() {
        return ComboSelection.code(cmbProduct);
    }

    public int selectedCartRow() {
        return TableSorting.selectedModelRow(tblCart);
    }

    public String seller() {
        return ComboSelection.code(cmbSeller);
    }

    public String paymentType() {
        return ComboSelection.code(cmbPaymentType);
    }

    public Integer customerId() {
        return ComboSelection.id(cmbCustomer);
    }

    public void showAgeStatus(String status, boolean verified) {
        ComponentStyles.showStatus(lblAgeStatus, status, verified);
    }

    public void clearCart() {
        cartModel.setRowCount(0);
    }

    public void addCartRow(Object[] values) {
        cartModel.addRow(values);
    }

    public void showTotals(String subtotal, String discount, String total, String profit) {
        lblSubtotal.setText("Subtotal: " + subtotal);
        lblDiscount.setText(discount);
        lblTotal.setText("TOTAL DUE: " + total);
        lblProfit.setText("Gross profit: " + profit);
    }

    public void setSellers(String[] sellers, boolean enabled) {
        cmbSeller.setModel(new javax.swing.DefaultComboBoxModel<>(sellers));
        cmbSeller.setEnabled(enabled);
    }

    public void setPaymentTypes(String[] types) {
        cmbPaymentType.setModel(new javax.swing.DefaultComboBoxModel<>(types));
    }

    public void clearOptions() {
        cmbCustomer.removeAllItems();
        cmbProduct.removeAllItems();
    }

    public void addCustomer(String label) {
        cmbCustomer.addItem(label);
    }

    public void addProduct(String label) {
        cmbProduct.addItem(label);
    }

    private void configureWindow() {
        CalendarInput.install(txtDate, controller::clearAgeVerification);
        CalendarInput.install(txtBirthDate, controller::clearAgeVerification);
        lblBirthDate.setText("Customer birth date");
        lblSearchDate.setText("Sale date");
        InputHints.install(txtQuantity, "e.g. 2", "Number of units to sell.");
        InputHints.install(txtDiscount, "e.g. 10", "Enter 10 for a 10% discount.");
        TableSorting.install(tblCart, 2, 3, 4);
        InputHints.describe(btnVerifyAgeButton, "Verify that the customer is at least 18.");
        InputHints.describe(btnAddProductButton, "Add the selected product to the cart.");
        InputHints.describe(btnRemoveProductButton, "Remove this cart line.");
        InputHints.describe(btnApplyDiscountButton, "Apply a percentage to the subtotal.");
        InputHints.describe(btnNewSaleButton, "Clear the current sale and cart.");
        InputHints.describe(btnCompleteSaleButton, "Save the sale and update stock.");
        InputHints.describe(btnSearchDate, "Show sales for this date.");
        InputHints.describe(btnClearSearch, "Show all sales.");
        InputHints.describe(btnInvoiceSelected, "Generate the invoice for this sale.");
        InputHints.describe(btnDeleteSelectedSale, "Delete the sale and restore stock.");
        InputHints.describe(btnBackButton, "Return to the main menu.");
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        getRootPane().setDefaultButton(btnCompleteSaleButton);
    }

    private void configureSaleLayout() {
        setResizable(true);
        pnlMainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlSaleHeader.setBorder(javax.swing.BorderFactory.createTitledBorder("Sale details"));
        pnlCart.setBorder(javax.swing.BorderFactory.createTitledBorder("Cart and payment"));
        pnlHistory.setBorder(javax.swing.BorderFactory.createTitledBorder("Recorded sales"));

        javax.swing.GroupLayout header = new javax.swing.GroupLayout(pnlSaleHeader);
        pnlSaleHeader.setLayout(header);
        header.setAutoCreateGaps(true);
        header.setAutoCreateContainerGaps(true);
        header.setHorizontalGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(header.createSequentialGroup()
                        .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblSeller).addComponent(cmbSeller, 130, 150, 180))
                        .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblPaymentType).addComponent(cmbPaymentType, 130, 150, 180))
                        .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblCustomer).addComponent(cmbCustomer, 180, 250, Short.MAX_VALUE))
                        .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblDate).addComponent(txtDate, 110, 130, 160))
                        .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblBirthDate).addGroup(header.createSequentialGroup().addComponent(txtBirthDate, 130, 150, 180).addComponent(btnVerifyAgeButton))))
                .addGroup(header.createSequentialGroup()
                        .addComponent(lblAgeStatus).addGap(0, 0, Short.MAX_VALUE)));
        header.setVerticalGroup(header.createSequentialGroup()
                .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblSeller).addComponent(lblPaymentType).addComponent(lblCustomer)
                        .addComponent(lblDate).addComponent(lblBirthDate))
                .addGroup(header.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(cmbSeller, 32, 34, 36).addComponent(cmbPaymentType, 32, 34, 36)
                        .addComponent(cmbCustomer, 32, 34, 36).addComponent(txtDate, 32, 34, 36)
                        .addComponent(txtBirthDate, 32, 34, 36).addComponent(btnVerifyAgeButton, 32, 34, 36))
                .addComponent(lblAgeStatus));

        javax.swing.GroupLayout cart = new javax.swing.GroupLayout(pnlCart);
        pnlCart.setLayout(cart);
        cart.setAutoCreateGaps(true);
        cart.setAutoCreateContainerGaps(true);
        cart.setHorizontalGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(cart.createSequentialGroup()
                        .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblProduct).addComponent(cmbProduct, 250, 390, Short.MAX_VALUE))
                        .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblQuantity).addComponent(txtQuantity, 70, 80, 100))
                        .addComponent(btnAddProductButton).addComponent(btnRemoveProductButton))
                .addComponent(scrCart, 400, 650, Short.MAX_VALUE)
                .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cart.createSequentialGroup().addComponent(lblDiscountTitle).addComponent(txtDiscount, 55, 65, 80).addComponent(btnApplyDiscountButton))
                        .addComponent(lblSubtotal).addComponent(lblDiscount).addComponent(lblTotal).addComponent(lblProfit))
                .addGroup(cart.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnNewSaleButton).addComponent(btnCompleteSaleButton)));
        cart.setVerticalGroup(cart.createSequentialGroup()
                .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblProduct).addComponent(lblQuantity))
                .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(cmbProduct, 32, 34, 36).addComponent(txtQuantity, 32, 34, 36)
                        .addComponent(btnAddProductButton, 32, 34, 36).addComponent(btnRemoveProductButton, 32, 34, 36))
                .addComponent(scrCart, 180, 260, Short.MAX_VALUE)
                .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addGroup(cart.createSequentialGroup()
                                .addGroup(cart.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                                        .addComponent(lblDiscountTitle).addComponent(txtDiscount, 30, 32, 34).addComponent(btnApplyDiscountButton, 30, 32, 34))
                                .addComponent(lblSubtotal).addComponent(lblDiscount).addComponent(lblTotal).addComponent(lblProfit))
                        .addGroup(cart.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnNewSaleButton, 36, 38, 40).addComponent(btnCompleteSaleButton, 36, 40, 44))));

        javax.swing.GroupLayout history = new javax.swing.GroupLayout(pnlHistory);
        pnlHistory.setLayout(history);
        history.setAutoCreateGaps(true);
        history.setAutoCreateContainerGaps(true);
        history.setHorizontalGroup(history.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(history.createSequentialGroup().addComponent(lblSearchDate)
                        .addComponent(txtSearchDate, 110, 120, 150).addComponent(btnSearchDate).addComponent(btnClearSearch))
                .addComponent(scrSales, 390, 460, Short.MAX_VALUE)
                .addComponent(scrSaleSummary, 390, 460, Short.MAX_VALUE)
                .addComponent(scrSaleDetails, 390, 460, Short.MAX_VALUE)
                .addGroup(history.createSequentialGroup().addComponent(btnInvoiceSelected)
                        .addComponent(btnDeleteSelectedSale)));
        history.setVerticalGroup(history.createSequentialGroup()
                .addGroup(history.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(lblSearchDate).addComponent(txtSearchDate, 30, 32, 34)
                        .addComponent(btnSearchDate, 30, 32, 34).addComponent(btnClearSearch, 30, 32, 34))
                .addComponent(scrSales, 110, 145, 190)
                .addComponent(scrSaleSummary, 82, 98, 120)
                .addComponent(scrSaleDetails, 120, 150, Short.MAX_VALUE)
                .addGroup(history.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(btnInvoiceSelected, 36, 40, 44)
                        .addComponent(btnDeleteSelectedSale, 36, 40, 44)));

        javax.swing.GroupLayout main = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(main);
        main.setAutoCreateGaps(true);
        main.setAutoCreateContainerGaps(true);
        main.setHorizontalGroup(main.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblHeader)
                .addComponent(pnlSaleHeader)
                .addGroup(main.createSequentialGroup().addComponent(pnlCart, 760, 840, Short.MAX_VALUE)
                        .addComponent(pnlHistory, 420, 480, 560))
                .addComponent(btnBackButton, javax.swing.GroupLayout.Alignment.TRAILING));
        main.setVerticalGroup(main.createSequentialGroup()
                .addComponent(lblHeader)
                .addComponent(pnlSaleHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(main.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(pnlCart, 500, 560, Short.MAX_VALUE)
                        .addComponent(pnlHistory, 500, 560, Short.MAX_VALUE))
                .addComponent(btnBackButton));
        javax.swing.JScrollPane workspace = new javax.swing.JScrollPane(pnlMainPanel);
        workspace.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        workspace.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(workspace);
        pack();
    }

    private void configureTables() {
        RecordActions.setColumns(tblCart, "Code", "Product", "Quantity", "Unit price", "Amount");
        cartModel = (DefaultTableModel) tblCart.getModel();
        TableSorting.singleSelection(tblCart);
        RecordActions.setColumns(tblSales, "No.", "Date", "Seller", "Payment", "Customer", "Disc. %", "Total", "Profit");
        TableSorting.singleSelection(tblSales);
        RecordActions.setColumns(tblSaleDetails, "Code", "Product", "Quantity", "Unit price", "Amount");
        tblSaleDetails.getTableHeader().setReorderingAllowed(false);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        pnlSaleHeader = new javax.swing.JPanel();
        lblSeller = new javax.swing.JLabel();
        cmbSeller = new javax.swing.JComboBox<>();
        lblPaymentType = new javax.swing.JLabel();
        cmbPaymentType = new javax.swing.JComboBox<>();
        lblCustomer = new javax.swing.JLabel();
        cmbCustomer = new javax.swing.JComboBox<>();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        lblBirthDate = new javax.swing.JLabel();
        txtBirthDate = new javax.swing.JTextField();
        btnVerifyAgeButton = new javax.swing.JButton();
        lblAgeStatus = new javax.swing.JLabel();
        pnlCart = new javax.swing.JPanel();
        lblProduct = new javax.swing.JLabel();
        cmbProduct = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        btnAddProductButton = new javax.swing.JButton();
        btnRemoveProductButton = new javax.swing.JButton();
        scrCart = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        lblDiscountTitle = new javax.swing.JLabel();
        txtDiscount = new javax.swing.JTextField();
        btnApplyDiscountButton = new javax.swing.JButton();
        lblSubtotal = new javax.swing.JLabel();
        lblDiscount = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblProfit = new javax.swing.JLabel();
        btnNewSaleButton = new javax.swing.JButton();
        btnCompleteSaleButton = new javax.swing.JButton();
        pnlHistory = new javax.swing.JPanel();
        lblSearchDate = new javax.swing.JLabel();
        txtSearchDate = new javax.swing.JTextField();
        btnSearchDate = new javax.swing.JButton();
        btnClearSearch = new javax.swing.JButton();
        scrSales = new javax.swing.JScrollPane();
        tblSales = new javax.swing.JTable();
        scrSaleSummary = new javax.swing.JScrollPane();
        txaSaleSummary = new javax.swing.JTextArea();
        scrSaleDetails = new javax.swing.JScrollPane();
        tblSaleDetails = new javax.swing.JTable();
        btnInvoiceSelected = new javax.swing.JButton();
        btnDeleteSelectedSale = new javax.swing.JButton();
        btnBackButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Sales");
        setResizable(true);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblHeader.setText("Sales, discounts and age verification");
        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblHeader.setForeground(new java.awt.Color(33, 37, 41));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        pnlSaleHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblSeller.setText("Seller:");

        lblPaymentType.setText("Payment:");

        lblCustomer.setText("Customer:");

        lblDate.setText("Date:");

        lblBirthDate.setText("Birth date (YYYY-MM-DD):");

        btnVerifyAgeButton.setText("Verify age (18+)");
        btnVerifyAgeButton.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnVerifyAgeButton.setFocusPainted(false);
        btnVerifyAgeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                verifyAgeButtonActionPerformed(evt);
            }
        });

        lblAgeStatus.setText("Age not verified (18+ required)");
        lblAgeStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAgeStatus.setForeground(new java.awt.Color(180, 35, 24));

        javax.swing.GroupLayout pnlSaleHeaderLayout = new javax.swing.GroupLayout(pnlSaleHeader);
        pnlSaleHeader.setLayout(pnlSaleHeaderLayout);
        pnlSaleHeaderLayout.setHorizontalGroup(
            pnlSaleHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblSeller)
            .addComponent(cmbSeller, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblPaymentType)
            .addComponent(cmbPaymentType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCustomer)
            .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblDate)
            .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblBirthDate)
            .addComponent(txtBirthDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnVerifyAgeButton)
            .addComponent(lblAgeStatus)
        );
        pnlSaleHeaderLayout.setVerticalGroup(
            pnlSaleHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSaleHeaderLayout.createSequentialGroup()
                .addComponent(lblSeller)
                .addGap(6, 6, 6)
                .addComponent(cmbSeller, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblPaymentType)
                .addGap(6, 6, 6)
                .addComponent(cmbPaymentType, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblCustomer)
                .addGap(6, 6, 6)
                .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblDate)
                .addGap(6, 6, 6)
                .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblBirthDate)
                .addGap(6, 6, 6)
                .addComponent(txtBirthDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnVerifyAgeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblAgeStatus))
        );

        pnlCart.setBackground(new java.awt.Color(255, 255, 255));

        lblProduct.setText("Product:");

        lblQuantity.setText("Quantity:");

        btnAddProductButton.setText("Add product");
        btnAddProductButton.setFocusPainted(false);
        btnAddProductButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addProductButtonActionPerformed(evt);
            }
        });

        btnRemoveProductButton.setText("Remove line");
        btnRemoveProductButton.setFocusPainted(false);
        btnRemoveProductButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeProductButtonActionPerformed(evt);
            }
        });

        scrCart.setViewportView(tblCart);

        lblDiscountTitle.setText("Discount (%):");

        txtDiscount.setText("0");

        btnApplyDiscountButton.setText("Apply");
        btnApplyDiscountButton.setFocusPainted(false);
        btnApplyDiscountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                applyDiscountButtonActionPerformed(evt);
            }
        });

        lblSubtotal.setText("Subtotal: USD 0.00");

        lblDiscount.setText("Discount (0.0%): USD 0.00");

        lblTotal.setText("TOTAL DUE: USD 0.00");
        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblTotal.setForeground(new java.awt.Color(33, 37, 41));

        lblProfit.setText("Gross profit: USD 0.00 (0.00%)");
        lblProfit.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblProfit.setForeground(new java.awt.Color(25, 135, 84));

        btnNewSaleButton.setText("Clear sale");
        btnNewSaleButton.setFocusPainted(false);
        btnNewSaleButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                newSaleButtonActionPerformed(evt);
            }
        });

        btnCompleteSaleButton.setText("Complete sale");
        btnCompleteSaleButton.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnCompleteSaleButton.setFocusPainted(false);
        btnCompleteSaleButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                completeSaleButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlCartLayout = new javax.swing.GroupLayout(pnlCart);
        pnlCart.setLayout(pnlCartLayout);
        pnlCartLayout.setHorizontalGroup(
            pnlCartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblProduct)
            .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblQuantity)
            .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnAddProductButton)
            .addComponent(btnRemoveProductButton)
            .addComponent(scrCart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblDiscountTitle)
            .addComponent(txtDiscount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnApplyDiscountButton)
            .addComponent(lblSubtotal)
            .addComponent(lblDiscount)
            .addComponent(lblTotal)
            .addComponent(lblProfit)
            .addComponent(btnNewSaleButton)
            .addComponent(btnCompleteSaleButton)
        );
        pnlCartLayout.setVerticalGroup(
            pnlCartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCartLayout.createSequentialGroup()
                .addComponent(lblProduct)
                .addGap(6, 6, 6)
                .addComponent(cmbProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblQuantity)
                .addGap(6, 6, 6)
                .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnAddProductButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnRemoveProductButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(scrCart, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblDiscountTitle)
                .addGap(6, 6, 6)
                .addComponent(txtDiscount, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnApplyDiscountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblSubtotal)
                .addGap(6, 6, 6)
                .addComponent(lblDiscount)
                .addGap(6, 6, 6)
                .addComponent(lblTotal)
                .addGap(6, 6, 6)
                .addComponent(lblProfit)
                .addGap(6, 6, 6)
                .addComponent(btnNewSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnCompleteSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pnlHistory.setBackground(new java.awt.Color(255, 255, 255));

        lblSearchDate.setText("Date (YYYY-MM-DD):");
        btnSearchDate.setText("Search");
        btnSearchDate.setFocusPainted(false);
        btnClearSearch.setText("All");
        btnClearSearch.setFocusPainted(false);

        scrSales.setViewportView(tblSales);
        txaSaleSummary.setEditable(false);
        txaSaleSummary.setLineWrap(true);
        txaSaleSummary.setWrapStyleWord(true);
        txaSaleSummary.setRows(4);
        txaSaleSummary.setText("Select a sale to view its details.");
        scrSaleSummary.setViewportView(txaSaleSummary);
        scrSaleDetails.setViewportView(tblSaleDetails);
        btnInvoiceSelected.setText("Generate PDF invoice");
        btnInvoiceSelected.setFocusPainted(false);
        btnDeleteSelectedSale.setText("Delete sale");
        btnDeleteSelectedSale.setFocusPainted(false);

        javax.swing.GroupLayout pnlHistoryLayout = new javax.swing.GroupLayout(pnlHistory);
        pnlHistory.setLayout(pnlHistoryLayout);
        pnlHistoryLayout.setHorizontalGroup(
            pnlHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrSales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlHistoryLayout.setVerticalGroup(
            pnlHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrSales, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        btnBackButton.setText("Back to menu");
        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13));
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
            .addComponent(pnlSaleHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlHistory, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnBackButton)
        );
        pnlMainPanelLayout.setVerticalGroup(
            pnlMainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainPanelLayout.createSequentialGroup()
                .addComponent(lblHeader)
                .addGap(6, 6, 6)
                .addComponent(pnlSaleHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(pnlCart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(pnlHistory, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 780, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void verifyAgeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verifyAgeButtonActionPerformed
        controller.verifyAgeForm();
    }//GEN-LAST:event_verifyAgeButtonActionPerformed

    private void addProductButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addProductButtonActionPerformed
        controller.addProductForm();
    }//GEN-LAST:event_addProductButtonActionPerformed

    private void removeProductButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeProductButtonActionPerformed
        controller.removeProductForm();
    }//GEN-LAST:event_removeProductButtonActionPerformed

    private void applyDiscountButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_applyDiscountButtonActionPerformed
        controller.applyDiscountForm();
    }//GEN-LAST:event_applyDiscountButtonActionPerformed

    private void newSaleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newSaleButtonActionPerformed
        controller.resetForm();
    }//GEN-LAST:event_newSaleButtonActionPerformed

    private void completeSaleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_completeSaleButtonActionPerformed
        controller.completeSaleForm();
    }//GEN-LAST:event_completeSaleButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        controller.returnToMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnAddProductButton;
    private javax.swing.JButton btnApplyDiscountButton;
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnCompleteSaleButton;
    private javax.swing.JButton btnClearSearch;
    private javax.swing.JButton btnDeleteSelectedSale;
    private javax.swing.JButton btnInvoiceSelected;
    private javax.swing.JButton btnNewSaleButton;
    private javax.swing.JButton btnRemoveProductButton;
    private javax.swing.JButton btnSearchDate;
    private javax.swing.JButton btnVerifyAgeButton;
    private javax.swing.JComboBox<String> cmbCustomer;
    private javax.swing.JComboBox<String> cmbPaymentType;
    private javax.swing.JComboBox<String> cmbProduct;
    private javax.swing.JComboBox<String> cmbSeller;
    private javax.swing.JLabel lblAgeStatus;
    private javax.swing.JLabel lblBirthDate;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblDiscountTitle;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblPaymentType;
    private javax.swing.JLabel lblProduct;
    private javax.swing.JLabel lblProfit;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblSeller;
    private javax.swing.JLabel lblSearchDate;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlCart;
    private javax.swing.JPanel pnlHistory;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JPanel pnlSaleHeader;
    private javax.swing.JScrollPane scrCart;
    private javax.swing.JScrollPane scrSaleDetails;
    private javax.swing.JScrollPane scrSaleSummary;
    private javax.swing.JScrollPane scrSales;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblSaleDetails;
    private javax.swing.JTable tblSales;
    private javax.swing.JTextField txtBirthDate;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtDiscount;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtSearchDate;
    private javax.swing.JTextArea txaSaleSummary;
    //GEN-END:variables
}
