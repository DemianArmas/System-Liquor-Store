package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.report.CsvReport;
import ec.edu.espe.systemliquorstore.report.PdfReport;
import ec.edu.espe.systemliquorstore.report.ReportGenerator;
import ec.edu.espe.systemliquorstore.report.ReportRows;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static ec.edu.espe.systemliquorstore.report.ReportRows.money;

public class ReportService {
    public record BestSellerRow(
            String productCode,
            String productName,
            int unitsSold,
            double totalRevenue,
            double totalGrossProfit) {
    }

    public record PeriodSummary(
            int salesCount,
            double totalSales,
            double totalGrossProfit,
            double averageMarginPercentage) {
    }

    private final StoreData data;
    private final Map<PdfType, ReportGenerator> generators;

    public ReportService(StoreData data) {
        this.data = data;
        generators = createGenerators();
    }

    public PeriodSummary summarizePeriod(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        int count = 0;
        double salesTotal = 0.0;
        double profitTotal = 0.0;
        for (Sale sale : data.getSales()) {
            if (isInRange(sale, startDate, endDate)) {
                count++;
                salesTotal += sale.getTotalAmount();
                profitTotal += sale.calculateGrossProfit();
            }
        }
        double roundedSales = Validation.roundMoney(salesTotal);
        double roundedProfit = Validation.roundMoney(profitTotal);
        double margin = roundedSales > 0 ? Validation.roundMoney((roundedProfit / roundedSales) * 100.0) : 0.0;
        return new PeriodSummary(count, roundedSales, roundedProfit, margin);
    }

    public List<BestSellerRow> getBestSellers(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        Map<String, int[]> unitsMap = new LinkedHashMap<>();
        Map<String, double[]> moneyMap = new LinkedHashMap<>();
        Map<String, String> nameMap = new LinkedHashMap<>();

        for (Sale sale : data.getSales()) {
            if (!isInRange(sale, startDate, endDate)) {
                continue;
            }
            double discountFactor = 1.0 - (sale.getDiscountPercentage() / 100.0);
            for (SaleItem item : sale.getItems()) {
                String code = item.getProductCode();
                nameMap.put(code, item.getProductName());
                unitsMap.computeIfAbsent(code, k -> new int[]{0})[0] += item.getQuantity();
                double netRevenue = Validation.roundMoney(item.calculateSubtotal() * discountFactor);
                double profit = Validation.roundMoney(netRevenue - item.calculatePurchaseCost());
                double[] totals = moneyMap.computeIfAbsent(code, k -> new double[]{0.0, 0.0});
                totals[0] += netRevenue;
                totals[1] += profit;
            }
        }

        List<BestSellerRow> rows = new ArrayList<>();
        for (String code : unitsMap.keySet()) {
            int units = unitsMap.get(code)[0];
            double[] totals = moneyMap.get(code);
            rows.add(new BestSellerRow(
                    code,
                    nameMap.get(code),
                    units,
                    Validation.roundMoney(totals[0]),
                    Validation.roundMoney(totals[1])));
        }
        rows.sort(Comparator.comparingInt(BestSellerRow::unitsSold).reversed()
                .thenComparing(Comparator.comparingDouble(BestSellerRow::totalRevenue).reversed()));
        return rows;
    }

    public Path exportInventoryCsv(String directory) throws IOException {
        return new CsvReport(directory).exportInventory(data);
    }

    public Path exportSalesCsv(String directory, LocalDate startDate, LocalDate endDate) throws IOException {
        return new CsvReport(directory).exportSales(data, startDate, endDate);
    }

    public Path exportCustomerBalancesCsv(String directory) throws IOException {
        return new CsvReport(directory).exportCustomerBalances(data);
    }

    public enum PdfType {
        INVENTORY("Inventory"), SALES("Sales"), BALANCES("Customer balances"),
        PERIOD("Summary and best sellers"), CASH("Daily cash"),
        ORDERS("Purchase orders"), MOVEMENTS("Stock movements"),
        PAYMENTS("Customer payments");

        private final String label;

        PdfType(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public Path exportPdf(PdfType type, String directory, LocalDate start, LocalDate end) throws IOException {
        boolean dated = type != PdfType.INVENTORY && type != PdfType.BALANCES;
        if (dated) {
            validateDateRange(start, end);
        }
        String subtitle = (dated ? start + " to " + end : "Current status") + "  |  Amounts in USD";
        String filename = type.name().toLowerCase(java.util.Locale.ROOT) + (dated ? "_" + start + "_" + end : "");
        return generators.get(type).generate(directory, filename, subtitle, start, end);
    }

    private Map<PdfType, ReportGenerator> createGenerators() {
        Map<PdfType, ReportGenerator> reports = new EnumMap<>(PdfType.class);
        reports.put(PdfType.INVENTORY, (dir, file, subtitle, start, end) ->
                PdfReport.export(dir, file, PdfType.INVENTORY.toString(), subtitle, ReportRows.inventory(data),
                        15, 32, 14, 14, 11, 9, 10));
        reports.put(PdfType.SALES, (dir, file, subtitle, start, end) ->
                PdfReport.export(dir, file, PdfType.SALES.toString(), subtitle, ReportRows.sales(data, start, end),
                        8, 11, 12, 12, 21, 12, 12, 12, 13));
        reports.put(PdfType.BALANCES, (dir, file, subtitle, start, end) ->
                PdfReport.export(dir, file, PdfType.BALANCES.toString(), subtitle, ReportRows.customerBalances(data),
                        15, 58, 27));
        reports.put(PdfType.PERIOD, this::exportPeriodPdf);
        reports.put(PdfType.CASH, this::exportCashPdf);
        reports.put(PdfType.ORDERS, this::exportOrdersPdf);
        reports.put(PdfType.MOVEMENTS, this::exportMovementsPdf);
        reports.put(PdfType.PAYMENTS, this::exportPaymentsPdf);
        return Map.copyOf(reports);
    }

    private Path exportPeriodPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        var summary = summarizePeriod(start, end);
        subtitle += "  |  Sales: " + summary.salesCount() + "  |  Revenue: " + money(summary.totalSales())
                + "  |  Profit: " + money(summary.totalGrossProfit())
                + "  |  Margin: " + money(summary.averageMarginPercentage()) + "%";
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Code", "Product", "Units", "Revenue", "Gross profit"});
        for (BestSellerRow row : getBestSellers(start, end)) {
            rows.add(new String[]{row.productCode(), row.productName(), Integer.toString(row.unitsSold()),
                    money(row.totalRevenue()), money(row.totalGrossProfit())});
        }
        return PdfReport.export(directory, filename, PdfType.PERIOD.toString(), subtitle, rows, 15, 37, 12, 17, 19);
    }

    private Path exportCashPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Date", "Opening", "Expenses", "Expected", "Counted", "Difference"});
        int[] widths = new int[]{17, 16, 16, 17, 17, 17};
        for (var record : data.getCashRecords()) {
            if (within(record.getDate(), start, end)) {
                boolean counted = record.isCashCountRecorded();
                rows.add(new String[]{record.getDate().toString(), money(record.getOpeningCash()),
                        money(record.getTotalExpenses()), money(record.calculateExpectedCash(data.getSales(), data.getPayments())),
                        counted ? money(record.getCountedCash()) : "Pending",
                        counted ? money(record.calculateDifference(data.getSales(), data.getPayments())) : "—"});
            }
        }
        return PdfReport.export(directory, filename, PdfType.CASH.toString(), subtitle, rows, widths);
    }

    private Path exportOrdersPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Order", "Supplier (ID)", "Date", "Status", "Received date", "Product", "Units"});
        int[] widths = new int[]{9, 15, 13, 15, 14, 23, 11};
        for (var order : data.getOrders()) {
            if (within(order.getOrderDate(), start, end)) {
                for (var item : order.getItems()) {
                    rows.add(new String[]{Integer.toString(order.getOrderId()), Integer.toString(order.getSupplierId()),
                            order.getOrderDate().toString(), order.isPending() ? "Pending" : "Received",
                            order.isPending() ? "" : order.getReceivedDate().toString(), item.getProductCode(), Integer.toString(item.getQuantity())});
                }
            }
        }
        return PdfReport.export(directory, filename, PdfType.ORDERS.toString(), subtitle, rows, widths);
    }

    private Path exportMovementsPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Movement", "Date", "Product code", "Type", "Quantity"});
        int[] widths = new int[]{15, 18, 34, 17, 16};
        for (var movement : data.getMovements()) {
            if (within(movement.getDate(), start, end)) {
                rows.add(new String[]{Integer.toString(movement.getMovementId()), movement.getDate().toString(),
                        movement.getProductCode(), movement.getMovementType(), Integer.toString(movement.getQuantity())});
            }
        }
        return PdfReport.export(directory, filename, PdfType.MOVEMENTS.toString(), subtitle, rows, widths);
    }

    private Path exportPaymentsPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Payment", "Customer (ID)", "Date", "Amount"});
        int[] widths = new int[]{23, 27, 25, 25};
        for (var payment : data.getPayments()) {
            if (within(payment.getDate(), start, end)) {
                rows.add(new String[]{Integer.toString(payment.getPaymentId()), Integer.toString(payment.getCustomerId()),
                        payment.getDate().toString(), money(payment.getAmount())});
            }
        }
        return PdfReport.export(directory, filename, PdfType.PAYMENTS.toString(), subtitle, rows, widths);
    }

    private boolean within(LocalDate date, LocalDate start, LocalDate end) {
        return date.compareTo(start) >= 0 && date.compareTo(end) <= 0;
    }

    private boolean isInRange(Sale sale, LocalDate startDate, LocalDate endDate) {
        return sale.isCompleted() && within(sale.getDate(), startDate, endDate);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (!Validation.isValidDate(startDate) || !Validation.isValidDate(endDate)
                || startDate.compareTo(endDate) > 0) {
            throw new IllegalArgumentException("Enter valid dates (YYYY-MM-DD) with start on or before end.");
        }
    }
}

