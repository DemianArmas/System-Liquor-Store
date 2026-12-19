package ec.edu.espe.systemliquorstore.report;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.PaymentType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.Seller;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ReportRows {
    private ReportRows() { }

    public static List<String[]> inventory(StoreData data) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Code", "Product", "Purchase cost", "Selling price", "Stock", "Minimum", "Low stock"});
        for (Product product : data.getProducts()) {
            rows.add(new String[]{product.getProductCode(), product.getName(), money(product.getPurchaseCost()),
                    money(product.getSellingPrice()), String.valueOf(product.getStock()),
                    String.valueOf(product.getMinimumStock()), product.isLowStock() ? "Yes" : "No"});
        }

        return rows;
    }

    public static List<String[]> sales(StoreData data, LocalDate start, LocalDate end) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Sale", "Date", "Seller", "Payment method", "Customer", "Subtotal", "Discount", "Total", "Gross profit"});
        for (Sale sale : data.getSales()) {
            if (sale.isCompleted() && sale.getDate().compareTo(start) >= 0 && sale.getDate().compareTo(end) <= 0) {
                String customerName = "Walk-in customer";
                for (Customer customer : data.getCustomers()) {
                    if (customer.getCustomerId() == sale.getCustomerId()) {
                        customerName = customer.getName();
                    }
                }
                rows.add(new String[]{String.valueOf(sale.getSaleId()), sale.getDate().toString(),
                        sale.seller() == Seller.OWNER ? "Owner" : "Employee",
                        sale.paymentType() == PaymentType.CASH ? "Cash" : "Credit", customerName,
                        money(sale.getSubtotal()), money(sale.getDiscountAmount()), money(sale.getTotalAmount()),
                        money(sale.calculateGrossProfit())});
            }
        }

        return rows;
    }

    public static List<String[]> customerBalances(StoreData data) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Customer", "Name", "Outstanding balance"});
        for (Customer customer : data.getCustomers()) {
            rows.add(new String[]{String.valueOf(customer.getCustomerId()), customer.getName(),
                    money(customer.getOutstandingBalance(data.getSales(), data.getPayments()))});
        }

        return rows;
    }
    public static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

}

