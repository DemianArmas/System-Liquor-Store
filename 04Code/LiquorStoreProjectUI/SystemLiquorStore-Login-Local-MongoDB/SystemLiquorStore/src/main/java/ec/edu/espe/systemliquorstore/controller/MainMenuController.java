package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.CustomerFrame;
import ec.edu.espe.systemliquorstore.view.CustomerPaymentsFrame;
import ec.edu.espe.systemliquorstore.view.DailyCashFrame;
import ec.edu.espe.systemliquorstore.view.InventoryFrame;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.MainMenuFrame;
import ec.edu.espe.systemliquorstore.view.ProductFrame;
import ec.edu.espe.systemliquorstore.view.PurchaseOrderFrame;
import ec.edu.espe.systemliquorstore.view.ReportFrame;
import ec.edu.espe.systemliquorstore.view.SaleFrame;
import ec.edu.espe.systemliquorstore.view.SalesHistoryFrame;
import ec.edu.espe.systemliquorstore.view.SupplierFrame;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import javax.swing.JFrame;

public final class MainMenuController {

    private final ApplicationServices services;

    public MainMenuController() {
        this(ApplicationServices.inMemory());
    }

    public MainMenuController(ApplicationServices services) {
        this.services = services;
    }

    public void initializeMenu(MainMenuFrame view) {
        boolean canOpenAdmin = services.canOpenAdministrationModules();
        view.setAdministrationEnabled(canOpenAdmin);
        if (services.roleId() != null) {
            view.setProfileLabel(services.isAdministrator() ? "Perfil: Administrador" : "Perfil: Vendedor");
        }
        view.addCatalogMenuItem("Registrar abono", () -> openCustomerPayments(view), true);
        view.addOperationMenuItem("Alertas de stock bajo", () -> openLowStock(view), true);
        view.addOperationMenuItem("Movimientos de inventario", () -> openInventoryMovements(view), true);
        view.addOperationMenuItem("Historial de ventas", () -> openSalesHistory(view), true);
        view.addReportMenuItem("Exportar inventario CSV",
                () -> openReportExport(view, ReportExportAction.INVENTORY_CSV), canOpenAdmin);
        view.addReportMenuItem("Exportar ventas del mes CSV",
                () -> openReportExport(view, ReportExportAction.SALES_CSV), canOpenAdmin);
        view.addReportMenuItem("Exportar saldos de clientes CSV",
                () -> openReportExport(view, ReportExportAction.BALANCES_CSV), canOpenAdmin);
        view.addReportMenuItem("Exportar resumen del mes PDF",
                () -> openReportExport(view, ReportExportAction.PERIOD_PDF), canOpenAdmin);
    }

    public void openProducts(JFrame current) {
        open(current, new ProductFrame(new ProductFrameController(services)));
    }

    public void openSuppliers(JFrame current) {
        open(current, new SupplierFrame(new SupplierFrameController(services)));
    }

    public void openCustomers(JFrame current) {
        open(current, new CustomerFrame(new CustomerFrameController(services)));
    }

    public void openCustomerPayments(JFrame current) {
        open(current, new CustomerPaymentsFrame(new CustomerPaymentsController(services)));
    }

    public void openInventory(JFrame current) {
        open(current, new InventoryFrame(new InventoryFrameController(services)));
    }

    public void openLowStock(JFrame current) {
        InventoryFrame view = new InventoryFrame(new InventoryFrameController(services));
        open(current, view);
        view.focusLowStock();
    }

    public void openInventoryMovements(JFrame current) {
        InventoryFrame view = new InventoryFrame(new InventoryFrameController(services));
        open(current, view);
        view.focusMovements();
    }

    public void openSales(JFrame current) {
        open(current, new SaleFrame(new SaleFrameController(services)));
    }

    public void openSalesHistory(JFrame current) {
        open(current, new SalesHistoryFrame(new SalesHistoryController(services)));
    }

    public void openPurchaseOrders(JFrame current) {
        if (canOpenAdministrationModules(current)) {
            open(current, new PurchaseOrderFrame(new PurchaseOrderFrameController(services)));
        }
    }

    public void openDailyCash(JFrame current) {
        open(current, new DailyCashFrame(new DailyCashFrameController(services)));
    }

    public void openReports(JFrame current) {
        if (canOpenAdministrationModules(current)) {
            open(current, new ReportFrame(new ReportFrameController(services)));
        }
    }

    public void openReportExport(JFrame current, ReportExportAction export) {
        if (!canOpenAdministrationModules(current)) {
            return;
        }
        ReportFrameController controller = new ReportFrameController(services);
        open(current, new ReportFrame(controller));
        controller.exportFromMenu(export);
    }

    public void exit(JFrame current) {
        current.dispose();
    }

    public void logout(JFrame current) {
        open(current, new LoginFrame(new LoginController(services.withRole(null))));
    }

    public void returnToMenu(JFrame current) {
        open(current, new MainMenuFrame(new MainMenuController(services)));
    }

    public void showAbout(JFrame current) {
        ViewDialogs.info(current, "Sistema de gestión de Licorería El Gato");
    }

    private boolean canOpenAdministrationModules(JFrame current) {
        if (services.canOpenAdministrationModules()) {
            return true;
        }
        ViewDialogs.warn(current, "Esta opción requiere el perfil Administrador.",
                "Acceso denegado");
        return false;
    }

    private void open(JFrame current, JFrame next) {
        next.setLocationRelativeTo(current);
        next.setVisible(true);
        current.dispose();
    }
}
