package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.List;

public class Customer {
    private int customerId;
    private String name;
    private String nationalId;

    public Customer(int customerId, String name) {
        this(customerId, name, null);
    }

    public Customer(int customerId, String name, String nationalId) {
        if (customerId <= 0 || !Validation.isText(name)) {
            throw new IllegalArgumentException("Enter a positive customer ID and a name.");
        }
        this.customerId = customerId;
        this.name = name.trim();
        setNationalId(nationalId);
    }

    public Sale createCreditSale(int id, LocalDate date, String seller) {
        Sale sale = new Sale(id, date, seller, PaymentType.CREDIT.name());
        sale.assignCustomer(this);
        return sale;
    }

    public double getOutstandingBalance(List<Sale> sales, List<CustomerPayment> payments) {
        if (sales == null || payments == null) {
            throw new IllegalArgumentException("Sales and payments are required.");
        }
        double creditSales = 0;
        double paidAmount = 0;
        for (Sale sale : sales) {
            if (sale == null) {
                throw new IllegalArgumentException("Invalid sale in list.");
            }
            if (sale.isCompleted() && sale.getCustomerId() == customerId
                    && sale.paymentType() == PaymentType.CREDIT) {
                if (!sale.isValid()) {
                    throw new IllegalArgumentException("Invalid credit sale.");
                }
                creditSales += sale.getTotalAmount();
                if (!Validation.isFinite(creditSales)) {
                    throw new IllegalArgumentException("Credit sales total is too large.");
                }
            }
        }
        for (CustomerPayment payment : payments) {
            if (payment == null || !payment.isValid()) {
                throw new IllegalArgumentException("Invalid payment in list.");
            }
            if (payment.getCustomerId() == customerId) {
                paidAmount += payment.getAmount();
                if (!Validation.isFinite(paidAmount)) {
                    throw new IllegalArgumentException("Payment total is too large.");
                }
            }
        }
        double balance = Validation.roundMoney(creditSales - paidAmount);
        if (balance < 0) {
            throw new IllegalStateException("Payments exceed the outstanding debt.");
        }
        return balance;
    }

    public CustomerPayment createPayment(int id, LocalDate date, double amount) {
        return new CustomerPayment(id, customerId, date, amount);
    }

    public boolean isValid() {
        return customerId > 0 && Validation.isText(name)
                && (getNationalId().isEmpty() || Validation.isValidNationalId(getNationalId()));
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!Validation.isText(name)) {
            throw new IllegalArgumentException("Enter a customer name.");
        }
        this.name = name.trim();
    }

    public String getNationalId() {
        return nationalId == null ? "" : nationalId;
    }

    public void setNationalId(String nationalId) {
        String value = nationalId == null ? "" : nationalId.trim();
        if (!value.isEmpty() && !Validation.isValidNationalId(value)) {
            throw new IllegalArgumentException("The national ID must contain 10 digits.");
        }
        this.nationalId = value.isEmpty() ? null : value;
    }
}
