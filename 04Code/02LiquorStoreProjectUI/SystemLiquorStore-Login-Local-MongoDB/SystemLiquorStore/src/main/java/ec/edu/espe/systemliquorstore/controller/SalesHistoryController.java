package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.PaymentType;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.Seller;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.SalesHistoryPanel;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class SalesHistoryController extends ScreenController {

    private LocalDate activeSalesDate;
    private Screen parent;
    private SalesHistoryPanel view;
    private Runnable onSaleDeleted;
    private List<Sale> displayedSales = List.of();

    public SalesHistoryController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public SalesHistoryController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(Screen parent, SalesHistoryPanel view, Runnable onSaleDeleted) {
        this.parent = parent;
        this.view = view;
        this.onSaleDeleted = onSaleDeleted;
        view.bind(this::showSelectedSaleDetails, this::searchByDate, this::clearSearch,
                this::invoiceSelected, this::deleteSelected);
        view.setDeleteVisible(services.isAdministrator());
        view.clearDetails("Select a sale to view its details.");
        refresh();
    }

    public void returnToMenu() {
        returnToMenu(parent);
    }

    private Sale selectedSale() {
        int row = view.selectedRow();
        return row >= 0 && row < displayedSales.size() ? displayedSales.get(row) : null;
    }

    private String customerName(Sale sale) {
        if (sale.getCustomerId() <= 0) {
            return "Walk-in customer";
        }
        Customer customer = services.customers().findCustomer(sale.getCustomerId());
        return customer == null ? "Customer #" + sale.getCustomerId() : customer.getName();
    }

    void refresh() {
        view.clearSales();
        displayedSales = activeSalesDate == null
                ? services.sales().getCompletedSales()
                : services.sales().getCompletedSalesByDate(activeSalesDate);
        for (Sale sale : displayedSales) {
            String seller = sale.seller() == Seller.OWNER ? "Owner" : "Employee";
            String payment = sale.paymentType() == PaymentType.CASH ? "Cash" : "Credit";
            view.addSale(sale.getSaleId(), sale.getDate(), seller, payment, customerName(sale),
                    Formatting.percentage(sale.getDiscountPercentage()), Formatting.decimal(sale.getTotalAmount()),
                    Formatting.decimal(sale.calculateGrossProfit()));
        }
        if (displayedSales.isEmpty()) {
            view.clearDetails("No sales on this date.");
        }
    }

    public void showSelectedSaleDetails() {
        Sale sale = selectedSale();
        if (sale == null) {
            view.clearDetails("Select a sale to view its details.");
            return;
        }
        view.showDetails(saleSummary(sale), services.isAdministrator());
        for (SaleItem item : sale.getItems()) {
            view.addItem(SaleFrameController.itemRow(item));
        }
    }

    public void searchByDate() {
        LocalDate date = Validation.parseDate(view.searchDate());
        if (!Validation.isValidDate(date)) {
            dialogs.warn(parent, "Enter a date in YYYY-MM-DD format.");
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
        view.clearDetails("Select a sale to view its details.");
    }

    public void invoiceSelected() {
        Sale sale = selectedSale();
        generateInvoice(parent, sale, sale == null ? "Walk-in customer" : customerName(sale));
    }

    public void deleteSelected() {
        if (deleteSale(parent, selectedSale())) {
            if (onSaleDeleted != null) {
                onSaleDeleted.run();
            }
            refresh();
            view.clearDetails("Sale deleted.");
        }
    }

    public void generateInvoice(Screen parent, Sale sale, String customerName) {
        if (sale == null) {
            return;
        }
        try {
            Path invoice = services.invoices().generate(sale, customerName);
            dialogs.info(parent, "PDF invoice created:\n" + invoice.toAbsolutePath());
        } catch (IOException | RuntimeException exception) {
            dialogs.warn(parent, "Could not generate PDF invoice: " + exception.getMessage());
        }
    }

    public boolean deleteSale(Screen parent, Sale sale) {
        if (!services.isAdministrator()) {
            dialogs.warn(parent, "Only administrators can delete sales.");
            return false;
        }
        if (sale == null) {
            dialogs.warn(parent, "Select a sale from the history.");
            return false;
        }
        String message = "Delete sale #" + sale.getSaleId() + " for " + Formatting.money(sale.getTotalAmount())
                + "?\nStock will be restored.";
        if (!dialogs.confirm(parent, message)) {
            return false;
        }
        try {
            services.sales().deleteSale(sale.getSaleId());
            dialogs.info(parent, "Sale deleted and stock restored.");
            return true;
        } catch (RuntimeException exception) {
            dialogs.warn(parent, "Could not delete sale: " + exception.getMessage());
            return false;
        }
    }

    private String saleSummary(Sale sale) {
        return "Sale #" + sale.getSaleId() + "    Date: " + sale.getDate()
                + "\nSeller: " + sale.getSeller() + "    Payment: " + sale.getPaymentType()
                + "\nCustomer: " + customerName(sale) + "    Age verified: " + (sale.isAgeVerified() ? "Yes" : "No")
                + "\nSubtotal: " + Formatting.money(sale.getSubtotal())
                + "    Discount: " + Formatting.percentage(sale.getDiscountPercentage())
                + " (" + Formatting.money(sale.getDiscountAmount()) + ")"
                + "    Total: " + Formatting.money(sale.getTotalAmount())
                + "    Gross profit: " + Formatting.money(sale.calculateGrossProfit());
    }
}
