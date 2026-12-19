package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.MainMenuController;
import ec.edu.espe.systemliquorstore.port.MainMenuView;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.ComponentStyles;
import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

public final class MainMenuFrame extends JFrame implements MainMenuView {

    private final MainMenuController controller;

    public MainMenuFrame() {
        this(new MainMenuController());
    }

    public MainMenuFrame(MainMenuController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureMenuActions();
        configureHome();
        ComponentStyles.applyMenuFont(mnbMain, new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        controller.initializeMenu(this);
        setJMenuBar(mnbMain);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    public void setProfileLabel(String text) {
        lblSubtitle.setText(text);
    }

    public void setAdministrationEnabled(boolean enabled) {
        mniPurchaseOrders.setEnabled(enabled);
        mniReports.setEnabled(enabled);
    }

    public void addCatalogMenuItem(String label, Runnable action, boolean enabled) {
        addMenuAction(mnuCatalogs, label, action, enabled);
    }

    public void addOperationMenuItem(String label, Runnable action, boolean enabled) {
        addMenuAction(mnuOperations, label, action, enabled);
    }

    public void addReportMenuItem(String label, Runnable action, boolean enabled) {
        addMenuAction(mnuReports, label, action, enabled);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        pnlWelcome = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        mnbMain = new javax.swing.JMenuBar();
        mnuSystem = new javax.swing.JMenu();
        mniLogout = new javax.swing.JMenuItem();
        mniExit = new javax.swing.JMenuItem();
        mnuCatalogs = new javax.swing.JMenu();
        mniProducts = new javax.swing.JMenuItem();
        mniSuppliers = new javax.swing.JMenuItem();
        mniCustomers = new javax.swing.JMenuItem();
        mnuOperations = new javax.swing.JMenu();
        mniInventory = new javax.swing.JMenuItem();
        mniSales = new javax.swing.JMenuItem();
        mnuPurchases = new javax.swing.JMenu();
        mniPurchaseOrders = new javax.swing.JMenuItem();
        mnuReports = new javax.swing.JMenu();
        mniDailyCash = new javax.swing.JMenuItem();
        mniReports = new javax.swing.JMenuItem();
        mnuHelp = new javax.swing.JMenu();
        mniAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Main menu");

        pnlMainPanel.setBackground(new java.awt.Color(245, 247, 250));

        pnlWelcome.setBackground(new java.awt.Color(20, 41, 59));
        pnlWelcome.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 32));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Licorería El Gato");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 17));
        lblSubtitle.setForeground(new java.awt.Color(205, 225, 235));
        lblSubtitle.setText("Inventory, sales and customers");

        javax.swing.GroupLayout pnlWelcomeLayout = new javax.swing.GroupLayout(pnlWelcome);
        pnlWelcome.setLayout(pnlWelcomeLayout);
        pnlWelcomeLayout.setHorizontalGroup(
            pnlWelcomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWelcomeLayout.createSequentialGroup()
                .addGap(129, 129, 129)
                .addGroup(pnlWelcomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 407, Short.MAX_VALUE)
                    .addComponent(lblSubtitle, javax.swing.GroupLayout.DEFAULT_SIZE, 407, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlWelcomeLayout.setVerticalGroup(
            pnlWelcomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWelcomeLayout.createSequentialGroup()
                .addContainerGap(52, Short.MAX_VALUE)
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lblSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlMainPanelLayout = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(pnlMainPanelLayout);
        pnlMainPanelLayout.setHorizontalGroup(
            pnlMainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlWelcome, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlMainPanelLayout.setVerticalGroup(
            pnlMainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlWelcome, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        mnuSystem.setText("System");

        mniLogout.setText("Sign out");
        mnuSystem.add(mniLogout);

        mniExit.setText("Exit");
        mnuSystem.add(mniExit);

        mnbMain.add(mnuSystem);

        mnuCatalogs.setText("Catalogs");

        mniProducts.setText("Products");
        mnuCatalogs.add(mniProducts);

        mniSuppliers.setText("Suppliers");
        mnuCatalogs.add(mniSuppliers);

        mniCustomers.setText("Customers and credit");
        mnuCatalogs.add(mniCustomers);

        mnbMain.add(mnuCatalogs);

        mnuOperations.setText("Operations");

        mniInventory.setText("Inventory");
        mnuOperations.add(mniInventory);

        mniSales.setText("Sales");
        mnuOperations.add(mniSales);

        mnuPurchases.setText("Purchases");

        mniPurchaseOrders.setText("Purchase orders");
        mnuPurchases.add(mniPurchaseOrders);

        mnuOperations.add(mnuPurchases);

        mnbMain.add(mnuOperations);

        mnuReports.setText("Reports");

        mniDailyCash.setText("Daily cash");
        mnuReports.add(mniDailyCash);

        mniReports.setText("CSV and PDF reports");
        mnuReports.add(mniReports);

        mnbMain.add(mnuReports);

        mnuHelp.setText("Help");

        mniAbout.setText("About");
        mnuHelp.add(mniAbout);

        mnbMain.add(mnuHelp);

        setJMenuBar(mnbMain);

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

    private void configureHome() {
        Color ink = new Color(20, 41, 59);
        Color teal = new Color(10, 102, 91);
        lblSubtitle.setText("Inventory, sales and customers");
        pnlWelcome.setOpaque(false);
        lblTitle.setForeground(Color.WHITE);
        lblSubtitle.setForeground(new Color(205, 225, 235));

        JPanel hero = new JPanel(new java.awt.GridBagLayout());
        hero.setBackground(ink);
        hero.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 4, 0, teal));
        JPanel branding = new JPanel(new java.awt.GridLayout(2, 1, 0, 10));
        branding.setOpaque(false);
        branding.add(lblTitle);
        branding.add(lblSubtitle);
        hero.add(branding);

        JPanel content = new JPanel(new java.awt.BorderLayout());
        content.add(hero, java.awt.BorderLayout.CENTER);
        setContentPane(content);
    }

    private void configureMenuActions() {
        mniLogout.addActionListener(event -> controller.logout(this));
        mniExit.addActionListener(event -> controller.exit(this));
        mniProducts.addActionListener(event -> controller.openProducts(this));
        mniSuppliers.addActionListener(event -> controller.openSuppliers(this));
        mniCustomers.addActionListener(event -> controller.openCustomers(this));
        mniInventory.addActionListener(event -> controller.openInventory(this));
        mniSales.addActionListener(event -> controller.openSales(this));
        mniPurchaseOrders.addActionListener(event -> controller.openPurchaseOrders(this));
        mniDailyCash.addActionListener(event -> controller.openDailyCash(this));
        mniReports.addActionListener(event -> controller.openReports(this));
        mniAbout.addActionListener(event -> controller.showAbout(this));
    }

    private void addMenuAction(JMenu menu, String label, Runnable action, boolean enabled) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(menu.getFont());
        item.setEnabled(enabled);
        item.addActionListener(event -> action.run());
        menu.add(item);
    }

    //GEN-BEGIN:variables
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JMenuBar mnbMain;
    private javax.swing.JMenuItem mniAbout;
    private javax.swing.JMenuItem mniCustomers;
    private javax.swing.JMenuItem mniDailyCash;
    private javax.swing.JMenuItem mniExit;
    private javax.swing.JMenuItem mniInventory;
    private javax.swing.JMenuItem mniLogout;
    private javax.swing.JMenuItem mniProducts;
    private javax.swing.JMenuItem mniPurchaseOrders;
    private javax.swing.JMenuItem mniReports;
    private javax.swing.JMenuItem mniSales;
    private javax.swing.JMenuItem mniSuppliers;
    private javax.swing.JMenu mnuHelp;
    private javax.swing.JMenu mnuCatalogs;
    private javax.swing.JMenu mnuPurchases;
    private javax.swing.JMenu mnuReports;
    private javax.swing.JMenu mnuOperations;
    private javax.swing.JMenu mnuSystem;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JPanel pnlWelcome;
    //GEN-END:variables
}
