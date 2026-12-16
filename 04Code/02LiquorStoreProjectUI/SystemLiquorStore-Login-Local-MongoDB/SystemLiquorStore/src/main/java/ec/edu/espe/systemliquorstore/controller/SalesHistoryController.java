package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.SalesHistoryView;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Component;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JFrame;

public final class SalesHistoryController {

    private final StoreController store;
    private final ApplicationServices services;
    private LocalDate activeSalesDate;
    private JFrame parent;
    private SalesHistoryView view;
    private Runnable onSaleDeleted;
    private List<Sale> displayedSales = List.of();

    public SalesHistoryController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(JFrame parent, SalesHistoryView view, Runnable onSaleDeleted) {
        this.parent = parent;
        this.view = view;
        this.onSaleDeleted = onSaleDeleted;
        view.bind(this);
        view.setDeleteVisible(services.isAdministrator());
        view.clearDetails("Seleccione una venta para ver sus datos completos.");
        refresh();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(parent);
    }

    private Sale selectedSale() {
        int row = view.selectedRow();
        return row >= 0 && row < displayedSales.size() ? displayedSales.get(row) : null;
    }

    private String customerName(Sale sale) {
        if (sale.getCustomerId() <= 0) {
            return "Consumidor Final";
        }
        Customer customer = store.findCustomer(sale.getCustomerId());
        return customer == null ? "Cliente #" + sale.getCustomerId() : customer.getName();
    }

    void refresh() {
        view.clearSales();
        displayedSales = activeSalesDate == null
                ? store.getCompletedSales()
                : store.getCompletedSalesByDate(activeSalesDate);
        for (Sale sale : displayedSales) {
            view.addSale(sale, customerName(sale));
        }
        if (displayedSales.isEmpty()) {
            view.clearDetails("No hay ventas para la fecha indicada.");
        }
    }

    public void showSelectedSaleDetails() {
        Sale sale = selectedSale();
        if (sale == null) {
            view.clearDetails("Seleccione una venta para ver sus datos completos.");
            return;
        }
        view.showDetails(sale, customerName(sale), services.isAdministrator());
    }

    public void searchByDate() {
        LocalDate date = Validation.parseDate(view.searchDate());
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(parent, "Ingrese una fecha válida con formato YYYY-MM-DD.");
            return;
        }
        activeSalesDate = date;
        refresh();
        if (!displayedSales.isEmpty()) {
            view.selectFirstSale();
        }
    }

    public void clearSearch() {
        activeSalesDate = null;
        view.clearSearchDate();
        refresh();
        view.clearDetails("Seleccione una venta para ver sus datos completos.");
    }

    public void invoiceSelected() {
        Sale sale = selectedSale();
        generateInvoice(parent, sale, sale == null ? "Consumidor Final" : customerName(sale));
    }

    public void deleteSelected() {
        if (deleteSale(parent, selectedSale())) {
            if (onSaleDeleted != null) {
                onSaleDeleted.run();
            }
            refresh();
            view.clearDetails("La venta fue eliminada.");
        }
    }

    public void generateInvoice(Component parent, Sale sale, String customerName) {
        if (sale == null) {
            return;
        }
        try {
            Path invoice = store.generateInvoice(sale, customerName);
            ViewDialogs.info(parent, "Factura PDF generada:\n" + invoice.toAbsolutePath());
        } catch (IOException | RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo generar la factura PDF: " + exception.getMessage());
        }
    }

    public boolean deleteSale(Component parent, Sale sale) {
        if (!services.isAdministrator()) {
            ViewDialogs.warn(parent, "Solo el administrador puede eliminar ventas.");
            return false;
        }
        if (sale == null) {
            ViewDialogs.warn(parent, "Seleccione una venta del historial.");
            return false;
        }
        String message = "¿Eliminar la venta #" + sale.getSaleId() + " por " + Formatting.money(sale.getTotalAmount())
                + "?\nSe eliminará su factura de los registros y se devolverán las unidades al inventario.";
        if (!ViewDialogs.confirm(parent, message)) {
            return false;
        }
        try {
            store.deleteSale(sale.getSaleId());
            ViewDialogs.info(parent, "Venta eliminada y existencias restauradas.");
            return true;
        } catch (RuntimeException exception) {
            ViewDialogs.warn(parent, "No se pudo eliminar la venta: " + exception.getMessage());
            return false;
        }
    }
}
