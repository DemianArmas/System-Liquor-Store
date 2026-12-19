package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;

public class CustomerPayment {
    private int paymentId;
    private int customerId;
    private LocalDate date;
    private double amount;

    public CustomerPayment(int paymentId, int customerId, LocalDate date, double amount) {
        if (paymentId <= 0 || customerId <= 0 || !Validation.isValidDate(date)
                || !Validation.isMoney(amount) || amount <= 0) {
            throw new IllegalArgumentException("Enter valid IDs, a date and a positive payment with at most two decimal places.");
        }
        this.paymentId = paymentId;
        this.customerId = customerId;
        this.date = date;
        this.amount = amount;
    }

    public boolean isValid() {
        return paymentId > 0 && customerId > 0 && Validation.isValidDate(date)
                && Validation.isMoney(amount) && amount > 0;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }
}
