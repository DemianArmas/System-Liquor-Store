package ec.edu.espe.systemliquorstore.port;

import java.time.LocalDate;

public interface SalesHistoryPanel {
    void bind(Runnable select, Runnable search, Runnable clear, Runnable invoice, Runnable delete);
    void setDeleteVisible(boolean visible);
    String searchDate();
    void clearSearchDate();
    int selectedRow();
    void selectFirstSale();
    void clearSales();
    void addSale(int id, LocalDate date, String seller, String payment, String customer,
            String discount, String total, String profit);
    void clearDetails(String message);
    void showDetails(String summary, boolean canDelete);
    void addItem(Object[] values);
}
