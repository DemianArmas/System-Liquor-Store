package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.controller.*;
import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.Dialogs;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.*;
import java.awt.Component;
import javax.swing.JFrame;

public enum SwingNavigator implements Navigator {
    INSTANCE;

    private final Dialogs dialogs = new ViewDialogs();

    @Override
    public Dialogs dialogs() {
        return dialogs;
    }

    @Override
    public void show(Screen current, Destination destination, ApplicationServices services, ReportExportAction export) {
        ReportFrameController reports = destination == Destination.REPORTS
                ? new ReportFrameController(services, this) : null;
        JFrame next = switch (destination) {
            case WELCOME -> new WelcomeFrame(new WelcomeFrameController(services, this));
            case LOGIN -> new LoginFrame(new LoginController(services, this));
            case MAIN_MENU -> new MainMenuFrame(new MainMenuController(services, this));
            case USERS -> new UserFrame(new UserController(services, this));
            case PRODUCTS -> new ProductFrame(new ProductFrameController(services, this));
            case SUPPLIERS -> new SupplierFrame(new SupplierFrameController(services, this));
            case CUSTOMERS -> new CustomerFrame(new CustomerFrameController(services, this));
            case PAYMENTS -> new CustomerPaymentsFrame(new CustomerPaymentsController(services, this));
            case SALES -> new SaleFrame(new SaleFrameController(services, this));
            case HISTORY -> new SalesHistoryFrame(new SalesHistoryController(services, this));
            case ORDERS -> new PurchaseOrderFrame(new PurchaseOrderFrameController(services, this));
            case DAILY_CASH -> new DailyCashFrame(new DailyCashFrameController(services, this));
            case INVENTORY, LOW_STOCK, MOVEMENTS -> new InventoryFrame(new InventoryFrameController(services, this));
            case REPORTS -> new ReportFrame(reports);
        };
        open(current, next);
        if (reports != null && export != null) {
            reports.exportFromMenu(export);
        }
        if (next instanceof InventoryFrame inventory) {
            if (destination == Destination.LOW_STOCK) {
                inventory.focusLowStock();
            } else if (destination == Destination.MOVEMENTS) {
                inventory.focusMovements();
            }
        }
    }

    private void open(Screen current, JFrame next) {
        next.setLocationRelativeTo(current instanceof Component component ? component : null);
        next.setVisible(true);
        if (current != null) {
            current.dispose();
        }
    }
}
