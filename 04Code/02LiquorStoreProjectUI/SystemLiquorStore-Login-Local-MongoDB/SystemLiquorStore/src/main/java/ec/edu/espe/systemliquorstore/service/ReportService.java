package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.report.CsvReport;
import ec.edu.espe.systemliquorstore.report.PdfReport;
import ec.edu.espe.systemliquorstore.report.ReportRows;
import java.time.LocalDate;
import static ec.edu.espe.systemliquorstore.report.ReportRows.money;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public ReportService(StoreData data) {
        this.data = data;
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
        INVENTORY("Inventario"), SALES("Ventas"), BALANCES("Saldos de clientes"),
        PERIOD("Resumen y productos más vendidos"), CASH("Caja diaria"),
        ORDERS("Órdenes a proveedores"), MOVEMENTS("Movimientos de inventario"),
        PAYMENTS("Abonos de clientes");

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
        String subtitle = (dated ? start + " al " + end : "Estado actual") + "  |  Importes en USD";
        String filename = type.name().toLowerCase(java.util.Locale.ROOT) + (dated ? "_" + start + "_" + end : "");
        return switch (type) {
            case INVENTORY -> PdfReport.export(directory, filename, type.toString(), subtitle,
                    ReportRows.inventory(data), 15, 32, 14, 14, 11, 9, 10);
            case SALES -> PdfReport.export(directory, filename, type.toString(), subtitle,
                    ReportRows.sales(data, start, end), 8, 11, 12, 12, 21, 12, 12, 12, 13);
            case BALANCES -> PdfReport.export(directory, filename, type.toString(), subtitle,
                    ReportRows.customerBalances(data), 15, 58, 27);
            case PERIOD -> exportPeriodPdf(directory, filename, subtitle, start, end);
            case CASH, ORDERS, MOVEMENTS, PAYMENTS -> exportOperationsPdf(type, directory, filename, subtitle, start, end);
        };
    }

    private Path exportPeriodPdf(String directory, String filename, String subtitle, LocalDate start, LocalDate end)
            throws IOException {
        var summary = summarizePeriod(start, end);
        subtitle += "  |  Ventas: " + summary.salesCount() + "  |  Ingresos: " + money(summary.totalSales())
                + "  |  Ganancia: " + money(summary.totalGrossProfit())
                + "  |  Margen: " + money(summary.averageMarginPercentage()) + "%";
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Código", "Producto", "Unidades", "Ingresos", "Ganancia bruta"});
        for (BestSellerRow row : getBestSellers(start, end)) {
            rows.add(new String[]{row.productCode(), row.productName(), Integer.toString(row.unitsSold()),
                    money(row.totalRevenue()), money(row.totalGrossProfit())});
        }
        return PdfReport.export(directory, filename, PdfType.PERIOD.toString(), subtitle, rows, 15, 37, 12, 17, 19);
    }

    private Path exportOperationsPdf(PdfType type, String directory, String filename, String subtitle,
            LocalDate start, LocalDate end) throws IOException {
        List<String[]> rows = new ArrayList<>();
        int[] widths;
        switch (type) {
            case CASH -> {
                rows.add(new String[]{"Fecha", "Apertura", "Gastos", "Esperado", "Contado", "Diferencia"});
                widths = new int[]{17, 16, 16, 17, 17, 17};
                for (var record : data.getCashRecords()) {
                    if (within(record.getDate(), start, end)) {
                        boolean counted = record.isCashCountRecorded();
                        rows.add(new String[]{record.getDate().toString(), money(record.getOpeningCash()),
                                money(record.getTotalExpenses()), money(record.calculateExpectedCash(data.getSales(), data.getPayments())),
                                counted ? money(record.getCountedCash()) : "Pendiente",
                                counted ? money(record.calculateDifference(data.getSales(), data.getPayments())) : "—"});
                    }
                }
            }
            case ORDERS -> {
                rows.add(new String[]{"Orden", "Proveedor (ID)", "Fecha", "Estado", "Recepción", "Producto", "Unidades"});
                widths = new int[]{9, 15, 13, 15, 14, 23, 11};
                for (var order : data.getOrders()) {
                    if (within(order.getOrderDate(), start, end)) {
                        for (var item : order.getItems()) {
                            rows.add(new String[]{Integer.toString(order.getOrderId()), Integer.toString(order.getSupplierId()),
                                    order.getOrderDate().toString(), order.isPending() ? "Pendiente" : "Recibida",
                                    order.isPending() ? "" : order.getReceivedDate().toString(), item.getProductCode(), Integer.toString(item.getQuantity())});
                        }
                    }
                }
            }
            case MOVEMENTS -> {
                rows.add(new String[]{"Movimiento", "Fecha", "Código de producto", "Tipo", "Cantidad"});
                widths = new int[]{15, 18, 34, 17, 16};
                for (var movement : data.getMovements()) {
                    if (within(movement.getDate(), start, end)) {
                        rows.add(new String[]{Integer.toString(movement.getMovementId()), movement.getDate().toString(),
                                movement.getProductCode(), movement.getMovementType(), Integer.toString(movement.getQuantity())});
                    }
                }
            }
            case PAYMENTS -> {
                rows.add(new String[]{"Abono", "Cliente (ID)", "Fecha", "Importe"});
                widths = new int[]{23, 27, 25, 25};
                for (var payment : data.getPayments()) {
                    if (within(payment.getDate(), start, end)) {
                        rows.add(new String[]{Integer.toString(payment.getPaymentId()), Integer.toString(payment.getCustomerId()),
                                payment.getDate().toString(), money(payment.getAmount())});
                    }
                }
            }
            default -> throw new IllegalArgumentException("Reporte no disponible.");
        }
        return PdfReport.export(directory, filename, type.toString(), subtitle, rows, widths);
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
            throw new IllegalArgumentException("Revise el rango de fechas (formato YYYY-MM-DD y fecha inicial <= final).");
        }
    }
}

