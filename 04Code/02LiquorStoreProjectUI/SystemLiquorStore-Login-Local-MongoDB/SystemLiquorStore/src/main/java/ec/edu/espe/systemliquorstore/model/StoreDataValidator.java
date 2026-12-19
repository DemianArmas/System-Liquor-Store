package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class StoreDataValidator {
    private final Set<String> products = new HashSet<>();
    private final Set<Integer> suppliers = new HashSet<>();
    private final Set<Integer> customers = new HashSet<>();
    private final Map<Integer, Double> credits = new HashMap<>();
    private final Map<Integer, Double> payments = new HashMap<>();
    private final Map<LocalDate, Double> receipts = new HashMap<>();

    String validate(StoreData data) {
        try {
            validateCatalogs(data);
            validateInventory(data);
            validateSales(data);
            validatePayments(data);
            validateCash(data);
            return "";
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        } catch (NullPointerException | IllegalStateException exception) {
            return "Invalid or incomplete store data.";
        }
    }

    private void validateCatalogs(StoreData data) {
        for (Product product : data.getProducts()) {
            String code = product.getProductCode();
            require(product.isValid() && code.equals(code.trim().toUpperCase(Locale.ROOT)), "Invalid product or code.");
            require(products.add(code), "Product code " + code + " is duplicated.");
        }
        for (Supplier supplier : data.getSuppliers()) {
            require(supplier.isValid(), "Invalid supplier.");
            require(suppliers.add(supplier.getSupplierId()), "Supplier ID " + supplier.getSupplierId() + " is duplicated.");
        }
        for (Customer customer : data.getCustomers()) {
            require(customer.isValid(), "Invalid customer.");
            require(customers.add(customer.getCustomerId()), "Customer ID " + customer.getCustomerId() + " is duplicated.");
        }
    }

    private void validateInventory(StoreData data) {
        Set<Integer> movements = new HashSet<>();
        for (StockMovement movement : data.getMovements()) {
            require(movement.isValid() && products.contains(movement.getProductCode()), "Invalid movement or missing product.");
            require(movements.add(movement.getMovementId()), "Duplicate movement ID.");
        }
        Set<Integer> orders = new HashSet<>();
        for (PurchaseOrder order : data.getOrders()) {
            require(order.isValid() && suppliers.contains(order.getSupplierId()), "Invalid order or missing supplier.");
            require(orders.add(order.getOrderId()), "Duplicate order ID.");
            for (PurchaseOrderItem item : order.getItems()) {
                require(products.contains(item.getProductCode()), "Order refers to a missing product.");
            }
        }
    }

    private void validateSales(StoreData data) {
        Set<Integer> ids = new HashSet<>();
        for (Sale sale : data.getSales()) {
            require(sale.isCompleted() && sale.isValid(), "History requires valid completed sales.");
            require(ids.add(sale.getSaleId()), "Duplicate sale ID.");
            require(sale.getCustomerId() == 0 || customers.contains(sale.getCustomerId()), "Sale refers to a missing customer.");
            for (SaleItem item : sale.getItems()) {
                require(products.contains(item.getProductCode()), "Sale refers to a missing product.");
            }
            if (sale.paymentType() == PaymentType.CREDIT) {
                credits.merge(sale.getCustomerId(), sale.getTotalAmount(), Double::sum);
            } else {
                receipts.merge(sale.getDate(), sale.getTotalAmount(), Double::sum);
            }
        }
    }

    private void validatePayments(StoreData data) {
        Set<Integer> ids = new HashSet<>();
        for (CustomerPayment payment : data.getPayments()) {
            require(payment.isValid() && customers.contains(payment.getCustomerId()), "Invalid payment or missing customer.");
            require(ids.add(payment.getPaymentId()), "Duplicate payment ID.");
            payments.merge(payment.getCustomerId(), payment.getAmount(), Double::sum);
            receipts.merge(payment.getDate(), payment.getAmount(), Double::sum);
        }
        for (int id : customers) {
            double balance = credits.getOrDefault(id, 0.0) - payments.getOrDefault(id, 0.0);
            require(Validation.roundMoney(balance) >= 0, "Payments exceed the outstanding debt.");
        }
    }

    private void validateCash(StoreData data) {
        Set<LocalDate> dates = new HashSet<>();
        for (DailyCashRecord record : data.getCashRecords()) {
            require(record.isValid(), "Invalid daily cash record.");
            require(dates.add(record.getDate()), "Duplicate cash date.");
            double total = record.getOpeningCash() + receipts.getOrDefault(record.getDate(), 0.0);
            Validation.roundMoney(total - record.getTotalExpenses());
        }
    }

    private static void require(boolean valid, String message) {
        if (!valid) {
            throw new IllegalArgumentException(message);
        }
    }
}
