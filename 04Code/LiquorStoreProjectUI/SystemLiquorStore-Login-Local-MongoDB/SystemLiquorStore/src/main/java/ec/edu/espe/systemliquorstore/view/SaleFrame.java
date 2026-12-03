package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SaleFrame extends javax.swing.JFrame {

    private record CartLine(String productCode, int quantity) {
    }

    private final ApplicationServices services;
    private final List<CartLine> cartLines = new ArrayList<>();
    private String verifiedBirthDate;
    private double discountPercentage;
    private DefaultTableModel cartModel;
    private DefaultTableModel salesModel;

    public SaleFrame() {
        this(ApplicationServices.inMemory());
    }

    public SaleFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureTables();
        configureWindow();
        dateField.setText(ViewDialogs.today());
        discountField.setText("0");
        refreshCombos();
        refreshCartAndTotals();
        refreshSalesTable();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(completeSaleButton);
    }

    private void configureTables() {
        cartModel = (DefaultTableModel) cartTable.getModel();
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getTableHeader().setReorderingAllowed(false);

        salesModel = (DefaultTableModel) salesTable.getModel();
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        salesTable.getTableHeader().setReorderingAllowed(false);
    }

    private void addProductToCart() {
        String productCode = getSelectedCode(productCombo);
        if (productCode == null) {
            ViewDialogs.warn(this, "Seleccione un producto disponible.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                ViewDialogs.warn(this, "La cantidad debe ser mayor que cero.");
                return;
            }
            Product product = services.store().findProduct(productCode);
            if (product == null) {
                ViewDialogs.warn(this, "El producto no existe.");
                return;
            }
            int currentInCart = 0;
            for (CartLine line : cartLines) {
                if (line.productCode().equalsIgnoreCase(product.getProductCode())) {
                    currentInCart += line.quantity();
                }
            }
            if (currentInCart + quantity > product.getStock()) {
                ViewDialogs.warn(this, "Stock insuficiente para " + product.getName()
                        + ". Disponible: " + product.getStock() + ".");
                return;
            }
            cartLines.add(new CartLine(product.getProductCode(), quantity));
            quantityField.setText("");
            refreshCartAndTotals();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese una cantidad entera válida.");
        }
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            ViewDialogs.warn(this, "Seleccione una línea del carrito para quitar.");
            return;
        }
        cartLines.remove(row);
        refreshCartAndTotals();
    }

    private void applyDiscount() {
        try {
            double pct = Double.parseDouble(discountField.getText().trim());
            if (!Validation.isFinite(pct) || pct < 0 || pct >= 100) {
                ViewDialogs.warn(this, "El descuento debe estar entre 0% y menos de 100%.");
                return;
            }
            discountPercentage = pct;
            refreshCartAndTotals();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(this, "Ingrese un porcentaje de descuento numérico válido.");
        }
    }

    private void verifyCustomerAge() {
        String date = dateField.getText().trim();
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(this, "Ingrese una fecha de venta válida (YYYY-MM-DD).");
            return;
        }
        String birthDate = birthDateField.getText().trim();
        try {
            Sale temp = new Sale(1, date, "OWNER", "CASH");
            int age = temp.calculateAge(birthDate);
            temp.confirmAge(birthDate);
            verifiedBirthDate = birthDate;
            ageStatusLabel.setForeground(new Color(25, 135, 84));
            ageStatusLabel.setText("Edad verificada: " + age + " años (Apto 18+)");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            verifiedBirthDate = null;
            ageStatusLabel.setForeground(new Color(180, 35, 24));
            ageStatusLabel.setText("No apto: " + exception.getMessage());
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private void completeSale() {
        if (cartLines.isEmpty()) {
            ViewDialogs.warn(this, "Agregue al menos un producto al detalle de venta.");
            return;
        }
        try {
            Sale draft = buildDraftSale(true);
            if (!ViewDialogs.confirm(this, "¿Completar venta por " + ViewDialogs.money(draft.calculateTotal()) + "?")) {
                return;
            }
            services.sales().completeSale(draft);
            resetSaleForm();
            refreshCombos();
            refreshSalesTable();
            ViewDialogs.info(this, "Venta #" + draft.getSaleId() + " registrada. Total: "
                    + ViewDialogs.money(draft.calculateTotal())
                    + " | Ganancia bruta: " + ViewDialogs.money(draft.calculateGrossProfit()));
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(this, exception.getMessage());
        }
    }

    private Sale buildDraftSale(boolean requireAgeVerification) {
        String date = dateField.getText().trim();
        String seller = getSelectedCode(sellerCombo);
        String paymentType = getSelectedCode(paymentTypeCombo);
        Integer customerId = getSelectedId(customerCombo);

        Sale draft = services.sales().createDraftSale(date, seller, paymentType, customerId);
        for (CartLine line : cartLines) {
            services.sales().addProductToSale(draft, line.productCode(), line.quantity());
        }
        if (discountPercentage > 0) {
            draft.applyDiscount(discountPercentage);
        }
        if (verifiedBirthDate != null) {
            draft.confirmAge(verifiedBirthDate);
        } else if (requireAgeVerification) {
            throw new BusinessRuleException("Debe verificar que el cliente tenga al menos 18 años antes de completar la venta.");
        }
        return draft;
    }

    private void resetSaleForm() {
        cartLines.clear();
        verifiedBirthDate = null;
        discountPercentage = 0.0;
        quantityField.setText("");
        birthDateField.setText("");
        discountField.setText("0");
        dateField.setText(ViewDialogs.today());
        ageStatusLabel.setForeground(new Color(180, 35, 24));
        ageStatusLabel.setText("Edad no verificada (Requerido 18+)");
        refreshCartAndTotals();
    }

    private void refreshCartAndTotals() {
        cartModel.setRowCount(0);
        double subtotal = 0.0;
        double purchaseCost = 0.0;
        for (CartLine line : cartLines) {
            Product product = services.store().findProduct(line.productCode());
            if (product == null) {
                continue;
            }
            SaleItem item = new SaleItem(product.getProductCode(), product.getName(), line.quantity(),
                    product.getPurchaseCost(), product.getSellingPrice());
            subtotal += item.calculateSubtotal();
            purchaseCost += item.calculatePurchaseCost();
            cartModel.addRow(new Object[]{
                item.getProductCode(),
                item.getProductName(),
                item.getQuantity(),
                String.format(Locale.US, "%.2f", item.getUnitSellingPrice()),
                String.format(Locale.US, "%.2f", item.calculateSubtotal())
            });
        }
        double roundedSubtotal = Validation.roundMoney(subtotal);
        double discountAmt = Validation.roundMoney(roundedSubtotal * (discountPercentage / 100.0));
        double total = Validation.roundMoney(roundedSubtotal - discountAmt);
        double profit = Validation.roundMoney(total - purchaseCost);
        double margin = total > 0 ? Validation.roundMoney((profit / total) * 100.0) : 0.0;

        subtotalLabel.setText("Subtotal: " + ViewDialogs.money(roundedSubtotal));
        discountLabel.setText("Descuento (" + String.format(Locale.US, "%.1f", discountPercentage) + "%): " + ViewDialogs.money(discountAmt));
        totalLabel.setText("TOTAL A PAGAR: " + ViewDialogs.money(total));
        profitLabel.setText("Ganancia Bruta (US-007): " + ViewDialogs.money(profit) + " (" + String.format(Locale.US, "%.2f", margin) + "%)");
    }

    private void refreshCombos() {
        sellerCombo.removeAllItems();
        sellerCombo.addItem("OWNER - Propietario");
        sellerCombo.addItem("EMPLOYEE - Empleado");

        paymentTypeCombo.removeAllItems();
        paymentTypeCombo.addItem("CASH - Contado");
        paymentTypeCombo.addItem("CREDIT - Crédito");

        customerCombo.removeAllItems();
        customerCombo.addItem("0 - Consumidor Final");
        for (Customer customer : services.store().getCustomers()) {
            customerCombo.addItem(customer.getCustomerId() + " - " + customer.getName());
        }

        productCombo.removeAllItems();
        for (Product product : services.store().getProducts()) {
            productCombo.addItem(product.getProductCode() + " - " + product.getName()
                    + " (Stock: " + product.getStock() + " | " + ViewDialogs.money(product.getSellingPrice()) + ")");
        }
    }

    private void refreshSalesTable() {
        salesModel.setRowCount(0);
        for (Sale sale : services.sales().getCompletedSales()) {
            String customerName = "Consumidor Final";
            if (sale.getCustomerId() > 0) {
                Customer customer = services.store().findCustomer(sale.getCustomerId());
                customerName = customer != null ? customer.getName() : "Cliente #" + sale.getCustomerId();
            }
            salesModel.addRow(new Object[]{
                sale.getSaleId(),
                sale.getDate(),
                "OWNER".equals(sale.getSeller()) ? "Propietario" : "Empleado",
                "CASH".equals(sale.getPaymentType()) ? "Contado" : "Crédito",
                customerName,
                String.format(Locale.US, "%.1f%%", sale.getDiscountPercentage()),
                String.format(Locale.US, "%.2f", sale.getTotalAmount()),
                String.format(Locale.US, "%.2f", sale.calculateGrossProfit())
            });
        }
    }

    private Integer getSelectedId(javax.swing.JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return 0;
        }
        String text = item.toString();
        int idx = text.indexOf(" - ");
        return idx > 0 ? Integer.parseInt(text.substring(0, idx).trim()) : 0;
    }

    private String getSelectedCode(javax.swing.JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String text = item.toString();
        int idx = text.indexOf(" - ");
        return idx > 0 ? text.substring(0, idx).trim() : text.trim();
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
        saleHeaderPanel = new javax.swing.JPanel();
        sellerLabel = new javax.swing.JLabel();
        sellerCombo = new javax.swing.JComboBox<>();
        paymentTypeLabel = new javax.swing.JLabel();
        paymentTypeCombo = new javax.swing.JComboBox<>();
        customerLabel = new javax.swing.JLabel();
        customerCombo = new javax.swing.JComboBox<>();
        dateLabel = new javax.swing.JLabel();
        dateField = new javax.swing.JTextField();
        birthDateLabel = new javax.swing.JLabel();
        birthDateField = new javax.swing.JTextField();
        verifyAgeButton = new javax.swing.JButton();
        ageStatusLabel = new javax.swing.JLabel();
        cartPanel = new javax.swing.JPanel();
        productLabel = new javax.swing.JLabel();
        productCombo = new javax.swing.JComboBox<>();
        quantityLabel = new javax.swing.JLabel();
        quantityField = new javax.swing.JTextField();
        addProductButton = new javax.swing.JButton();
        removeProductButton = new javax.swing.JButton();
        cartScrollPane = new javax.swing.JScrollPane();
        cartTable = new javax.swing.JTable();
        discountLabelTitle = new javax.swing.JLabel();
        discountField = new javax.swing.JTextField();
        applyDiscountButton = new javax.swing.JButton();
        subtotalLabel = new javax.swing.JLabel();
        discountLabel = new javax.swing.JLabel();
        totalLabel = new javax.swing.JLabel();
        profitLabel = new javax.swing.JLabel();
        newSaleButton = new javax.swing.JButton();
        completeSaleButton = new javax.swing.JButton();
        historyPanel = new javax.swing.JPanel();
        salesScrollPane = new javax.swing.JScrollPane();
        salesTable = new javax.swing.JTable();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Ventas");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        headerLabel.setForeground(new java.awt.Color(33, 37, 41));
        headerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerLabel.setText("Registro de Ventas, Descuentos y Verificación de Edad (US-004 / US-008 / US-010)");

        saleHeaderPanel.setBackground(new java.awt.Color(255, 255, 255));
        saleHeaderPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos de la Venta y Verificación 18+"));

        sellerLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        sellerLabel.setText("Vendedor:");

        sellerCombo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        paymentTypeLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        paymentTypeLabel.setText("Forma Pago:");

        paymentTypeCombo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        customerLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        customerLabel.setText("Cliente:");

        customerCombo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        dateLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        dateLabel.setText("Fecha:");

        dateField.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        birthDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        birthDateLabel.setText("Nacimiento Cliente (YYYY-MM-DD):");

        birthDateField.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        verifyAgeButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        verifyAgeButton.setText("Verificar Edad (18+)");
        verifyAgeButton.setFocusPainted(false);
        verifyAgeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                verifyAgeButtonActionPerformed(evt);
            }
        });

        ageStatusLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        ageStatusLabel.setForeground(new java.awt.Color(180, 35, 24));
        ageStatusLabel.setText("Edad no verificada (Requerido 18+)");

        javax.swing.GroupLayout saleHeaderPanelLayout = new javax.swing.GroupLayout(saleHeaderPanel);
        saleHeaderPanel.setLayout(saleHeaderPanelLayout);
        saleHeaderPanelLayout.setHorizontalGroup(
            saleHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(saleHeaderPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(saleHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(saleHeaderPanelLayout.createSequentialGroup()
                        .addComponent(sellerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(sellerCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(paymentTypeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(paymentTypeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(customerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(customerCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(dateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dateField, javax.swing.GroupLayout.DEFAULT_SIZE, 113, Short.MAX_VALUE))
                    .addGroup(saleHeaderPanelLayout.createSequentialGroup()
                        .addComponent(birthDateLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(birthDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(verifyAgeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(ageStatusLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        saleHeaderPanelLayout.setVerticalGroup(
            saleHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(saleHeaderPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(saleHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(sellerLabel)
                    .addComponent(sellerCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(paymentTypeLabel)
                    .addComponent(paymentTypeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(customerLabel)
                    .addComponent(customerCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateLabel)
                    .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(saleHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(birthDateLabel)
                    .addComponent(birthDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(verifyAgeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ageStatusLabel))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        cartPanel.setBackground(new java.awt.Color(255, 255, 255));
        cartPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Detalle de Productos y Descuentos"));

        productLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        productLabel.setText("Producto:");

        productCombo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        quantityLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        quantityLabel.setText("Cantidad:");

        quantityField.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        addProductButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        addProductButton.setText("Agregar Producto");
        addProductButton.setFocusPainted(false);
        addProductButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addProductButtonActionPerformed(evt);
            }
        });

        removeProductButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        removeProductButton.setText("Quitar Línea");
        removeProductButton.setFocusPainted(false);
        removeProductButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeProductButtonActionPerformed(evt);
            }
        });

        cartTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Cantidad", "Precio Unit. (USD)", "Subtotal (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        cartScrollPane.setViewportView(cartTable);

        discountLabelTitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        discountLabelTitle.setText("Descuento (%):");

        discountField.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        applyDiscountButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        applyDiscountButton.setText("Aplicar");
        applyDiscountButton.setFocusPainted(false);
        applyDiscountButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                applyDiscountButtonActionPerformed(evt);
            }
        });

        subtotalLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        subtotalLabel.setText("Subtotal: USD 0.00");

        discountLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        discountLabel.setText("Descuento (0.0%): USD 0.00");

        totalLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        totalLabel.setForeground(new java.awt.Color(33, 37, 41));
        totalLabel.setText("TOTAL A PAGAR: USD 0.00");

        profitLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        profitLabel.setForeground(new java.awt.Color(25, 135, 84));
        profitLabel.setText("Ganancia Bruta (US-007): USD 0.00 (0.00%)");

        newSaleButton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        newSaleButton.setText("Limpiar Venta");
        newSaleButton.setFocusPainted(false);
        newSaleButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                newSaleButtonActionPerformed(evt);
            }
        });

        completeSaleButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        completeSaleButton.setText("Completar Venta");
        completeSaleButton.setFocusPainted(false);
        completeSaleButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                completeSaleButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout cartPanelLayout = new javax.swing.GroupLayout(cartPanel);
        cartPanel.setLayout(cartPanelLayout);
        cartPanelLayout.setHorizontalGroup(
            cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cartPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cartPanelLayout.createSequentialGroup()
                        .addComponent(productLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(quantityLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(addProductButton, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(removeProductButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(cartScrollPane)
                    .addGroup(cartPanelLayout.createSequentialGroup()
                        .addComponent(discountLabelTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(discountField, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(applyDiscountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(subtotalLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(discountLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(totalLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(cartPanelLayout.createSequentialGroup()
                        .addComponent(profitLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(newSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(completeSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        cartPanelLayout.setVerticalGroup(
            cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cartPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(productLabel)
                    .addComponent(productCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(quantityLabel)
                    .addComponent(quantityField, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addProductButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(removeProductButton, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(cartScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(discountLabelTitle)
                    .addComponent(discountField, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(applyDiscountButton, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(subtotalLabel)
                    .addComponent(discountLabel)
                    .addComponent(totalLabel))
                .addGap(8, 8, 8)
                .addGroup(cartPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(profitLabel)
                    .addComponent(newSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(completeSaleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        historyPanel.setBackground(new java.awt.Color(255, 255, 255));
        historyPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Historial de Ventas Completadas"));

        salesTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Fecha", "Vendedor", "Pago", "Cliente", "Descuento", "Total (USD)", "Ganancia (USD)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        salesScrollPane.setViewportView(salesTable);

        javax.swing.GroupLayout historyPanelLayout = new javax.swing.GroupLayout(historyPanel);
        historyPanel.setLayout(historyPanelLayout);
        historyPanelLayout.setHorizontalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(salesScrollPane)
                .addGap(12, 12, 12))
        );
        historyPanelLayout.setVerticalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(salesScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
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
                .addGap(18, 18, 18)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(saleHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cartPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(historyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(headerLabel)
                .addGap(8, 8, 8)
                .addComponent(saleHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(cartPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(historyPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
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

    private void verifyAgeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verifyAgeButtonActionPerformed
        verifyCustomerAge();
    }//GEN-LAST:event_verifyAgeButtonActionPerformed

    private void addProductButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addProductButtonActionPerformed
        addProductToCart();
    }//GEN-LAST:event_addProductButtonActionPerformed

    private void removeProductButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeProductButtonActionPerformed
        removeSelectedCartItem();
    }//GEN-LAST:event_removeProductButtonActionPerformed

    private void applyDiscountButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_applyDiscountButtonActionPerformed
        applyDiscount();
    }//GEN-LAST:event_applyDiscountButtonActionPerformed

    private void newSaleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newSaleButtonActionPerformed
        resetSaleForm();
    }//GEN-LAST:event_newSaleButtonActionPerformed

    private void completeSaleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_completeSaleButtonActionPerformed
        completeSale();
    }//GEN-LAST:event_completeSaleButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        returnToMainMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SaleFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addProductButton;
    private javax.swing.JLabel ageStatusLabel;
    private javax.swing.JButton applyDiscountButton;
    private javax.swing.JButton backButton;
    private javax.swing.JTextField birthDateField;
    private javax.swing.JLabel birthDateLabel;
    private javax.swing.JPanel cartPanel;
    private javax.swing.JScrollPane cartScrollPane;
    private javax.swing.JTable cartTable;
    private javax.swing.JButton completeSaleButton;
    private javax.swing.JComboBox<String> customerCombo;
    private javax.swing.JLabel customerLabel;
    private javax.swing.JTextField dateField;
    private javax.swing.JLabel dateLabel;
    private javax.swing.JTextField discountField;
    private javax.swing.JLabel discountLabel;
    private javax.swing.JLabel discountLabelTitle;
    private javax.swing.JLabel headerLabel;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JButton newSaleButton;
    private javax.swing.JComboBox<String> paymentTypeCombo;
    private javax.swing.JLabel paymentTypeLabel;
    private javax.swing.JComboBox<String> productCombo;
    private javax.swing.JLabel productLabel;
    private javax.swing.JLabel profitLabel;
    private javax.swing.JTextField quantityField;
    private javax.swing.JLabel quantityLabel;
    private javax.swing.JButton removeProductButton;
    private javax.swing.JPanel saleHeaderPanel;
    private javax.swing.JScrollPane salesScrollPane;
    private javax.swing.JTable salesTable;
    private javax.swing.JComboBox<String> sellerCombo;
    private javax.swing.JLabel sellerLabel;
    private javax.swing.JLabel subtotalLabel;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JButton verifyAgeButton;
    // End of variables declaration//GEN-END:variables
}
