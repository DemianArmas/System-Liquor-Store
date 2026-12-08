package ec.edu.espe.systemliquorstore.report;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shared report rows, with the column headings in the first row. */
public final class ReportRows {
    private ReportRows() { }

    public static List<String[]> inventory(StoreData data) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Código", "Producto", "Costo de compra", "Precio de venta", "Existencias", "Mínimo", "Stock bajo"});
        for (Product product : data.getProducts()) {
            rows.add(new String[]{product.getProductCode(), product.getName(), money(product.getPurchaseCost()),
                    money(product.getSellingPrice()), String.valueOf(product.getStock()),
                    String.valueOf(product.getMinimumStock()), product.isLowStock() ? "Sí" : "No"});
        }

        return rows;
    }

    public static List<String[]> sales(StoreData data, String start, String end) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Venta", "Fecha", "Vendedor", "Forma de pago", "Cliente", "Subtotal", "Descuento", "Total", "Ganancia bruta"});
        for (Sale sale : data.getSales()) {
            if (sale.isCompleted() && sale.getDate().compareTo(start) >= 0 && sale.getDate().compareTo(end) <= 0) {
                String customerName = "Consumidor final";
                for (Customer customer : data.getCustomers()) {
                    if (customer.getCustomerId() == sale.getCustomerId()) {
                        customerName = customer.getName();
                    }
                }
                rows.add(new String[]{String.valueOf(sale.getSaleId()), sale.getDate(),
                        "OWNER".equals(sale.getSeller()) ? "Propietario" : "Empleado",
                        "CASH".equals(sale.getPaymentType()) ? "Contado" : "Crédito", customerName,
                        money(sale.getSubtotal()), money(sale.getDiscountAmount()), money(sale.getTotalAmount()),
                        money(sale.calculateGrossProfit())});
            }
        }

        return rows;
    }

    public static List<String[]> customerBalances(StoreData data) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Cliente", "Nombre", "Saldo pendiente"});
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

