package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;

public class CashExpense {
    private String description;
    private double amount;

    public CashExpense(String description, double amount) {
        if (!Validation.isText(description) || !Validation.isMoney(amount) || amount <= 0) {
            throw new IllegalArgumentException("Enter a description and a positive expense with up to two decimal places.");
        }
        this.description = description.trim();
        this.amount = amount;
    }

    public boolean isValid() {
        return Validation.isText(description) && Validation.isMoney(amount) && amount > 0;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }
}
