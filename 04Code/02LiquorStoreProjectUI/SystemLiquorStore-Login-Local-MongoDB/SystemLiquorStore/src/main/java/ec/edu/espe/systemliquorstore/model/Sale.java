package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private int saleId;
    private LocalDate date;
    private Seller seller;
    private PaymentType paymentType;
    private int customerId;
    private List<SaleItem> items;
    private double subtotal;
    private double discountPercentage;
    private double discountAmount;
    private double totalAmount;
    private boolean ageVerified;
    private boolean completed;

    private Sale() {
        this.items = new ArrayList<>();
    }

    public Sale(int saleId, LocalDate date, String seller, String paymentType) {
        if (saleId <= 0 || !Validation.isValidDate(date)
                || !Validation.isText(seller) || !Validation.isText(paymentType)) {
            throw new IllegalArgumentException("Invalid sale details.");
        }
        this.saleId = saleId;
        this.date = date;
        this.seller = Seller.parse(seller);
        this.paymentType = PaymentType.parse(paymentType);
        this.customerId = 0;
        this.items = new ArrayList<>();
        this.subtotal = 0;
        this.discountPercentage = 0;
        this.discountAmount = 0;
        this.totalAmount = 0;
        this.ageVerified = false;
        this.completed = false;
    }

    public static Sale restoreCompleted(int saleId, LocalDate date, String seller, String paymentType,
            int customerId, List<SaleItem> items, double subtotal, double discountPercentage,
            double discountAmount, double totalAmount, boolean ageVerified) {
        Sale sale = new Sale();
        sale.saleId = saleId;
        sale.date = date;
        sale.seller = Seller.parse(seller);
        sale.paymentType = PaymentType.parse(paymentType);
        sale.customerId = customerId;
        sale.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
        sale.subtotal = subtotal;
        sale.discountPercentage = discountPercentage;
        sale.discountAmount = discountAmount;
        sale.totalAmount = totalAmount;
        sale.ageVerified = ageVerified;
        sale.completed = true;
        if (!sale.isValid()) {
            throw new IllegalArgumentException("The saved sale failed validation.");
        }
        return sale;
    }

    public SaleItem addProduct(Product product, int quantity) {
        requireDraft();
        if (product == null || !product.isValid() || quantity <= 0) {
            throw new IllegalArgumentException("Select a valid product and enter a positive quantity.");
        }
        long accumulatedQuantity = (long) getProductQuantity(product.getProductCode()) + quantity;
        if (accumulatedQuantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Product quantity is too large.");
        }
        SaleItem item = new SaleItem(product.getProductCode(), product.getName(), quantity,
                product.getPurchaseCost(), product.getSellingPrice());
        if (!item.isValid()) {
            throw new IllegalArgumentException("Line amount is too large.");
        }
        List<SaleItem> updated = new ArrayList<>(items);
        updated.add(item);
        SaleTotals totals = SaleTotals.calculate(updated, discountPercentage);
        items.add(item);
        setTotals(totals);
        return item;
    }

    public void assignCustomer(Customer customer) {
        requireDraft();
        if (customer == null || !customer.isValid()) {
            throw new IllegalArgumentException("Select a registered customer.");
        }
        customerId = customer.getCustomerId();
    }

    public void applyDiscount(double percentage) {
        requireDraft();
        setTotals(SaleTotals.calculate(items, percentage));
        discountPercentage = percentage;
    }

    private void setTotals(SaleTotals totals) {
        subtotal = totals.subtotal();
        discountAmount = totals.discount();
        totalAmount = totals.total();
    }

    public double calculateSubtotal() {
        return SaleTotals.calculate(items, discountPercentage).subtotal();
    }

    public double calculateTotal() {
        return SaleTotals.calculate(items, discountPercentage).total();
    }

    public double calculateGrossProfit() {
        return SaleTotals.calculate(items, discountPercentage).profit();
    }

    public double calculateMargin() {
        SaleTotals totals = SaleTotals.calculate(items, discountPercentage);
        if (totals.total() <= 0) {
            throw new BusinessRuleException("Total must be positive to calculate margin.");
        }
        return totals.margin();
    }

    public int calculateAge(LocalDate birthDate) {
        return AgePolicy.calculateAge(date, birthDate);
    }

    public void confirmAge(LocalDate birthDate) {
        requireDraft();
        ageVerified = false;
        AgePolicy.requireAdult(date, birthDate);
        ageVerified = true;
    }

    public void validateCompletion() {
        requireDraft();
        if (!isValid()) {
            throw new BusinessRuleException("Check the products, total, customer and age verification.");
        }
    }

    public void complete() {
        validateCompletion();
        completed = true;
    }

    public int getProductQuantity(String productCode) {
        if (!Validation.isText(productCode)) {
            throw new IllegalArgumentException("Enter a product code.");
        }
        long quantity = 0;
        for (SaleItem item : items) {
            if (item.getProductCode().equalsIgnoreCase(productCode.trim())) {
                quantity += item.getQuantity();
            }
        }
        if (quantity > Integer.MAX_VALUE) {
            throw new BusinessRuleException("Product quantity is too large.");
        }
        return (int) quantity;
    }

    public boolean isValid() {
        if (saleId <= 0 || !Validation.isValidDate(date) || seller == null || paymentType == null || items == null
                || customerId < 0 || (paymentType == PaymentType.CREDIT && customerId == 0)
                || items.isEmpty() || !ageVerified
                || !Validation.isFinite(discountPercentage)
                || discountPercentage < 0 || discountPercentage >= 100) {
            return false;
        }
        for (SaleItem item : items) {
            if (item == null || !item.isValid()) {
                return false;
            }
        }
        try {
            SaleTotals expected = SaleTotals.calculate(items, discountPercentage);
            return expected.total() > 0 && Validation.isMoney(subtotal)
                    && Validation.isMoney(discountAmount) && Validation.isMoney(totalAmount)
                    && Math.abs(subtotal - expected.subtotal()) < 0.001
                    && Math.abs(discountAmount - expected.discount()) < 0.001
                    && Math.abs(totalAmount - expected.total()) < 0.001;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private void requireDraft() {
        if (completed) {
            throw new BusinessRuleException("A completed sale cannot be edited or completed again.");
        }
    }

    public int getSaleId() {
        return saleId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSeller() {
        return seller().name();
    }

    public Seller seller() {
        return seller;
    }

    public String getPaymentType() {
        return paymentType().name();
    }

    public PaymentType paymentType() {
        return paymentType;
    }

    public int getCustomerId() {
        return customerId;
    }

    public List<SaleItem> getItems() {
        return new ArrayList<>(items);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public boolean isAgeVerified() {
        return ageVerified;
    }

    public boolean isCompleted() {
        return completed;
    }
}
