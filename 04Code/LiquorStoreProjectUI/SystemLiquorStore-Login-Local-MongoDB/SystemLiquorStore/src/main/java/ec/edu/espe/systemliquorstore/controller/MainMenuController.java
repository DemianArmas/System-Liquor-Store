package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.*;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/** Handles main-menu navigation and creates the requested module views. */
public final class MainMenuController {
    private final ApplicationServices services;
    public MainMenuController(ApplicationServices services) { this.services = services; }
    public void openProducts(JFrame current) { open(current, new ProductFrame(services)); }
    public void openSuppliers(JFrame current) { open(current, new SupplierFrame(services)); }
    public void openCustomers(JFrame current) { open(current, new CustomerFrame(services)); }
    public void openCustomerPayments(JFrame current) {
        open(current, new CustomerPaymentsFrame(services));
    }
    public void openInventory(JFrame current) { open(current, new InventoryFrame(services)); }
    public void openLowStock(JFrame current) {
        var view = new InventoryFrame(services);
        open(current, view);
        view.focusLowStock();
    }
    public void openInventoryMovements(JFrame current) {
        var view = new InventoryFrame(services);
        open(current, view);
        view.focusMovements();
    }
    public void openSales(JFrame current) { open(current, new SaleFrame(services)); }
    public void openSalesHistory(JFrame current) {
        open(current, new SalesHistoryFrame(services));
    }
    public void openPurchaseOrders(JFrame current) {
        if (canOpenAdministrationModules(current)) open(current, new PurchaseOrderFrame(services));
    }
    public void openDailyCash(JFrame current) { open(current, new DailyCashFrame(services)); }
    public void openReports(JFrame current) {
        if (canOpenAdministrationModules(current)) open(current, new ReportFrame(services));
    }
    public void openReportExport(JFrame current, ReportFrame.MenuExport export) {
        if (!canOpenAdministrationModules(current)) return;
        var view = new ReportFrame(services);
        open(current, view);
        view.exportFromMenu(export);
    }
    public void logout(JFrame current) { open(current, new LoginFrame(services.withRole(null))); }
    public void returnToMenu(JFrame current) { open(current, new MainMenuFrame(services)); }
    public void showAbout(JFrame current) {
        JOptionPane.showMessageDialog(current, "Sistema de gestión de Licorería El Gato",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean canOpenAdministrationModules(JFrame current) {
        if (services.canOpenAdministrationModules()) return true;
        JOptionPane.showMessageDialog(current, "Esta opción requiere el perfil Administrador.",
                "Acceso denegado", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    private void open(JFrame current, JFrame next) { next.setLocationRelativeTo(current); next.setVisible(true); current.dispose(); }
}
