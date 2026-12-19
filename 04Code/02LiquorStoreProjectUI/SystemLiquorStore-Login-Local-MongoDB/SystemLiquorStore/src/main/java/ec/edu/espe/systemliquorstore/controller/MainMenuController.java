package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.MainMenuView;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;

public final class MainMenuController extends ScreenController {


    public MainMenuController() {
        this(ApplicationServices.inMemory());
    }

    public MainMenuController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public MainMenuController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initializeMenu(MainMenuView view) {
        boolean canOpenAdmin = services.canOpenAdministrationModules();
        view.setAdministrationEnabled(canOpenAdmin);
        if (services.isAdministrator() && services.username() != null) {
            view.addCatalogMenuItem("User accounts", () -> dialogs.runAction(view,
                    () -> navigator.show(view, Destination.USERS, services)), true);
        }
        if (services.roleId() != null) {
            view.setProfileLabel(services.isAdministrator() ? "Profile: Administrator" : "Profile: Seller");
        }
        view.addCatalogMenuItem("Customer payments", () -> openCustomerPayments(view), true);
        view.addOperationMenuItem("Low stock alerts", () -> openLowStock(view), true);
        view.addOperationMenuItem("Stock movements", () -> openInventoryMovements(view), true);
        view.addOperationMenuItem("Sales history", () -> openSalesHistory(view), true);
        view.addReportMenuItem("Export inventory CSV",
                () -> openReportExport(view, ReportExportAction.INVENTORY_CSV), canOpenAdmin);
        view.addReportMenuItem("Export monthly sales CSV",
                () -> openReportExport(view, ReportExportAction.SALES_CSV), canOpenAdmin);
        view.addReportMenuItem("Export customer balances CSV",
                () -> openReportExport(view, ReportExportAction.BALANCES_CSV), canOpenAdmin);
        view.addReportMenuItem("Export monthly summary PDF",
                () -> openReportExport(view, ReportExportAction.PERIOD_PDF), canOpenAdmin);
    }

    public void openProducts(Screen current) {
        navigator.show(current, Destination.PRODUCTS, services);
    }

    public void openSuppliers(Screen current) {
        navigator.show(current, Destination.SUPPLIERS, services);
    }

    public void openCustomers(Screen current) {
        navigator.show(current, Destination.CUSTOMERS, services);
    }

    public void openCustomerPayments(Screen current) {
        navigator.show(current, Destination.PAYMENTS, services);
    }

    public void openInventory(Screen current) {
        navigator.show(current, Destination.INVENTORY, services);
    }

    public void openLowStock(Screen current) {
        navigator.show(current, Destination.LOW_STOCK, services);
    }

    public void openInventoryMovements(Screen current) {
        navigator.show(current, Destination.MOVEMENTS, services);
    }

    public void openSales(Screen current) {
        navigator.show(current, Destination.SALES, services);
    }

    public void openSalesHistory(Screen current) {
        navigator.show(current, Destination.HISTORY, services);
    }

    public void openPurchaseOrders(Screen current) {
        if (canOpenAdministrationModules(current)) {
            navigator.show(current, Destination.ORDERS, services);
        }
    }

    public void openDailyCash(Screen current) {
        navigator.show(current, Destination.DAILY_CASH, services);
    }

    public void openReports(Screen current) {
        if (canOpenAdministrationModules(current)) {
            navigator.show(current, Destination.REPORTS, services);
        }
    }

    public void openReportExport(Screen current, ReportExportAction export) {
        if (!canOpenAdministrationModules(current)) {
            return;
        }
        navigator.show(current, Destination.REPORTS, services, export);
    }

    public void exit(Screen current) {
        current.dispose();
    }

    public void logout(Screen current) {
        signOut(current);
    }

    public void showAbout(Screen current) {
        dialogs.info(current, "Licorería El Gato management system");
    }

    private boolean canOpenAdministrationModules(Screen current) {
        if (services.canOpenAdministrationModules()) {
            return true;
        }
        dialogs.warn(current, "Administrator access required.",
                "Access denied");
        return false;
    }
}
