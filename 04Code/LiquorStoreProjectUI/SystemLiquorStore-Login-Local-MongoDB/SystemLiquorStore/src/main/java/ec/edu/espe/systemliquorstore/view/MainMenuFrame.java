package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.MainMenuController;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.awt.Color;
import java.awt.Font;
import javax.swing.GroupLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Main application window with a conventional menu bar. */
public final class MainMenuFrame extends JFrame {
    private final MainMenuController controller;


    public MainMenuFrame() { this(ApplicationServices.inMemory()); }

    public MainMenuFrame(ApplicationServices services) {
        controller = new MainMenuController(services);
        initComponents();
        CompanyIcon.apply(this);
        configureMenuActions(services.canOpenAdministrationModules());
        configureHome();
        mniPurchaseOrders.setEnabled(services.canOpenAdministrationModules());
        mniReports.setEnabled(services.canOpenAdministrationModules());
        if (services.roleId() != null) {
            lblSubtitle.setText(services.isAdministrator() ? "Perfil: Administrador" : "Perfil: Vendedor");
        }
        setJMenuBar(mnbMain);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        pnlWelcome = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        mnbMain = new javax.swing.JMenuBar();
        mnuSistema = new javax.swing.JMenu();
        mniLogout = new javax.swing.JMenuItem();
        mniExit = new javax.swing.JMenuItem();
        mnuCatalogos = new javax.swing.JMenu();
        mniProducts = new javax.swing.JMenuItem();
        mniSuppliers = new javax.swing.JMenuItem();
        mniCustomers = new javax.swing.JMenuItem();
        mnuOperaciones = new javax.swing.JMenu();
        mniInventory = new javax.swing.JMenuItem();
        mniSales = new javax.swing.JMenuItem();
        mnuCompras = new javax.swing.JMenu();
        mniPurchaseOrders = new javax.swing.JMenuItem();
        mnuInformes = new javax.swing.JMenu();
        mniDailyCash = new javax.swing.JMenuItem();
        mniReports = new javax.swing.JMenuItem();
        mnuAyuda = new javax.swing.JMenu();
        mniAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Menú principal");

        pnlMainPanel.setBackground(new java.awt.Color(245, 247, 250));

        pnlWelcome.setBackground(new java.awt.Color(20, 41, 59));
        pnlWelcome.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Licorería El Gato");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 17)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(205, 225, 235));
        lblSubtitle.setText("Inventario, ventas y clientes");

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

        mnuSistema.setText("Sistema");

        mniLogout.setText("Cerrar sesion");
        mnuSistema.add(mniLogout);

        mniExit.setText("Salir");
        mnuSistema.add(mniExit);

        mnbMain.add(mnuSistema);

        mnuCatalogos.setText("Catalogos");

        mniProducts.setText("Productos");
        mnuCatalogos.add(mniProducts);

        mniSuppliers.setText("Proveedores");
        mnuCatalogos.add(mniSuppliers);

        mniCustomers.setText("Clientes y creditos");
        mnuCatalogos.add(mniCustomers);

        mnbMain.add(mnuCatalogos);

        mnuOperaciones.setText("Operaciones");

        mniInventory.setText("Inventario");
        mnuOperaciones.add(mniInventory);

        mniSales.setText("Ventas");
        mnuOperaciones.add(mniSales);

        mnuCompras.setText("Compras");

        mniPurchaseOrders.setText("Ordenes a proveedores");
        mnuCompras.add(mniPurchaseOrders);

        mnuOperaciones.add(mnuCompras);

        mnbMain.add(mnuOperaciones);

        mnuInformes.setText("Informes");

        mniDailyCash.setText("Caja diaria");
        mnuInformes.add(mniDailyCash);

        mniReports.setText("Reportes CSV y PDF");
        mnuInformes.add(mniReports);

        mnbMain.add(mnuInformes);

        mnuAyuda.setText("Ayuda");

        mniAbout.setText("Acerca de");
        mnuAyuda.add(mniAbout);

        mnbMain.add(mnuAyuda);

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
    }// </editor-fold>//GEN-END:initComponents

    private void configureHome() {
        Color ink = new Color(20, 41, 59);
        Color teal = new Color(10, 102, 91);
        lblSubtitle.setText("Inventario, ventas y clientes");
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

    private void configureMenuActions(boolean canOpenAdministrationModules) {
        mniLogout.addActionListener(event -> controller.logout(this));
        mniExit.addActionListener(event -> dispose());
        mniProducts.addActionListener(event -> controller.openProducts(this));
        mniSuppliers.addActionListener(event -> controller.openSuppliers(this));
        mniCustomers.addActionListener(event -> controller.openCustomers(this));
        mniInventory.addActionListener(event -> controller.openInventory(this));
        mniSales.addActionListener(event -> controller.openSales(this));
        mniPurchaseOrders.addActionListener(event -> controller.openPurchaseOrders(this));
        mniDailyCash.addActionListener(event -> controller.openDailyCash(this));
        mniReports.addActionListener(event -> controller.openReports(this));
        mniAbout.addActionListener(event -> controller.showAbout(this));

        addMenuAction(mnuCatalogos, "Registrar abono", () -> controller.openCustomerPayments(this), true);
        addMenuAction(mnuOperaciones, "Alertas de stock bajo", () -> controller.openLowStock(this), true);
        addMenuAction(mnuOperaciones, "Movimientos de inventario", () -> controller.openInventoryMovements(this), true);
        addMenuAction(mnuOperaciones, "Historial de ventas", () -> controller.openSalesHistory(this), true);
        addMenuAction(mnuInformes, "Exportar inventario CSV",
                () -> controller.openReportExport(this, ReportFrame.MenuExport.INVENTORY_CSV), canOpenAdministrationModules);
        addMenuAction(mnuInformes, "Exportar ventas del mes CSV",
                () -> controller.openReportExport(this, ReportFrame.MenuExport.SALES_CSV), canOpenAdministrationModules);
        addMenuAction(mnuInformes, "Exportar saldos de clientes CSV",
                () -> controller.openReportExport(this, ReportFrame.MenuExport.BALANCES_CSV), canOpenAdministrationModules);
        addMenuAction(mnuInformes, "Exportar resumen del mes PDF",
                () -> controller.openReportExport(this, ReportFrame.MenuExport.PERIOD_PDF), canOpenAdministrationModules);
    }

    private void addMenuAction(JMenu menu, String label, Runnable action, boolean enabled) {
        JMenuItem item = new JMenuItem(label);
        item.setEnabled(enabled);
        item.addActionListener(event -> action.run());
        menu.add(item);
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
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
    private javax.swing.JMenu mnuAyuda;
    private javax.swing.JMenu mnuCatalogos;
    private javax.swing.JMenu mnuCompras;
    private javax.swing.JMenu mnuInformes;
    private javax.swing.JMenu mnuOperaciones;
    private javax.swing.JMenu mnuSistema;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JPanel pnlWelcome;
    // End of variables declaration//GEN-END:variables

}



