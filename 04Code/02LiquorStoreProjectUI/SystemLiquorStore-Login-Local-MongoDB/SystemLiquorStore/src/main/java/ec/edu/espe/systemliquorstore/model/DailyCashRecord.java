package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyCashRecord {
    private LocalDate date;
    private double openingCash;
    private double countedCash;
    private boolean cashCountRecorded;
    private List<CashExpense> expenses;

    public DailyCashRecord(LocalDate date, double openingCash) {
        if (!Validation.isValidDate(date) || !Validation.isMoney(openingCash) || openingCash < 0) {
            throw new IllegalArgumentException("Enter a date and a nonnegative opening balance with up to two decimals.");
        }
        this.date = date;
        this.openingCash = openingCash;
        countedCash = 0;
        cashCountRecorded = false;
        expenses = new ArrayList<>();
    }

    public CashExpense addExpense(String description, double amount) {
        CashExpense expense = new CashExpense(description, amount);
        if (!Validation.isFinite(getTotalExpenses() + expense.getAmount())) {
            throw new IllegalArgumentException("Expense total is too large.");
        }
        expenses.add(expense);
        return expense;
    }

    public double getTotalExpenses() {
        double total = 0;
        for (CashExpense expense : expenses) {
            if (expense == null || !expense.isValid()) {
                throw new IllegalStateException("Invalid expense.");
            }
            total += expense.getAmount();
            if (!Validation.isFinite(total)) {
                throw new IllegalStateException("Expense total is too large.");
            }
        }
        return Validation.roundMoney(total);
    }

    public double calculateExpectedCash(List<Sale> sales, List<CustomerPayment> payments) {
        if (sales == null || payments == null) {
            throw new IllegalArgumentException("Sales and payments are required.");
        }
        double receipts = openingCash;
        for (Sale sale : sales) {
            if (sale == null) {
                throw new IllegalArgumentException("Invalid sale in list.");
            }
            if (sale.isCompleted() && sale.paymentType() == PaymentType.CASH
                    && date.equals(sale.getDate())) {
                if (!sale.isValid()) {
                    throw new IllegalArgumentException("Invalid cash sale.");
                }
                receipts += sale.getTotalAmount();
                if (!Validation.isFinite(receipts)) {
                    throw new IllegalArgumentException("Cash receipts are too large.");
                }
            }
        }
        for (CustomerPayment payment : payments) {
            if (payment == null || !payment.isValid()) {
                throw new IllegalArgumentException("Invalid payment in list.");
            }
            if (date.equals(payment.getDate())) {
                receipts += payment.getAmount();
                if (!Validation.isFinite(receipts)) {
                    throw new IllegalArgumentException("Cash receipts are too large.");
                }
            }
        }
        return Validation.roundMoney(receipts - getTotalExpenses());
    }

    public double calculateDifference(List<Sale> sales, List<CustomerPayment> payments) {
        if (!cashCountRecorded) {
            throw new IllegalStateException("Record the physical cash count first.");
        }
        return Validation.roundMoney(countedCash - calculateExpectedCash(sales, payments));
    }

    public void recordCount(double amount) {
        if (!Validation.isMoney(amount) || amount < 0) {
            throw new IllegalArgumentException("Enter a nonnegative cash count with up to two decimals.");
        }
        countedCash = amount;
        cashCountRecorded = true;
    }

    public boolean isValid() {
        if (!Validation.isValidDate(date) || !Validation.isMoney(openingCash)
                || openingCash < 0 || !Validation.isMoney(countedCash) || countedCash < 0
                || expenses == null || (!cashCountRecorded && countedCash != 0)) {
            return false;
        }
        double total = 0;
        for (CashExpense expense : expenses) {
            if (expense == null || !expense.isValid()) {
                return false;
            }
            total += expense.getAmount();
            if (!Validation.isFinite(total)) {
                return false;
            }
        }
        return true;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getOpeningCash() {
        return openingCash;
    }

    public double getCountedCash() {
        return countedCash;
    }

    public boolean isCashCountRecorded() {
        return cashCountRecorded;
    }

    public List<CashExpense> getExpenses() {
        return new ArrayList<>(expenses);
    }
}
