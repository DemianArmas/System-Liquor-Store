package ec.edu.espe.systemliquorstore.port;

public interface DailyCashView extends Screen {
    String date();
    String openingCash();
    String description();
    String expenseAmount();
    String countedCash();
    void setDate(String date);
    void clearOpening();
    void clearExpense();
    void clearCount();
    void showRegisterStatus(String status, boolean open);
    void showReceipts(String sales, String payments);
    void showTotals(String opening, String expenses, String expected);
    void showCount(String counted, String difference);
    void addExpenseRow(int position, String description, String amount);
}
