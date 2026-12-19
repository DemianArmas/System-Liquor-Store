package ec.edu.espe.systemliquorstore.port;

import java.time.LocalDate;

public interface CustomerPaymentsPanel {
    void onSelection(Runnable action);
    int selectedId();
    void selectCustomer(int id);
    void setDate(String value);
    String date();
    String amount();
    void clearAmount();
    void showSelectionPrompt();
    void showBalance(String message);
    void clearRows();
    void addCustomer(int id, String name, String nationalId, String balance);
    void addPayment(int id, int customerId, String name, LocalDate date, String amount);
    Integer selectedPaymentId();
}
