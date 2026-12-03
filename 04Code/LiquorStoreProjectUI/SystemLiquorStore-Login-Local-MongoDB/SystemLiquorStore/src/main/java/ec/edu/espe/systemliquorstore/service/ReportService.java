package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.report.CsvReport;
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

    public PeriodSummary summarizePeriod(String startDate, String endDate) {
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

    public List<BestSellerRow> getBestSellers(String startDate, String endDate) {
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

    public Path exportSalesCsv(String directory, String startDate, String endDate) throws IOException {
        return new CsvReport(directory).exportSales(data, startDate, endDate);
    }

    public Path exportCustomerBalancesCsv(String directory) throws IOException {
        return new CsvReport(directory).exportCustomerBalances(data);
    }

    private boolean isInRange(Sale sale, String startDate, String endDate) {
        return sale.isCompleted()
                && sale.getDate().compareTo(startDate) >= 0
                && sale.getDate().compareTo(endDate) <= 0;
    }

    private void validateDateRange(String startDate, String endDate) {
        if (!Validation.isValidDate(startDate) || !Validation.isValidDate(endDate)
                || startDate.compareTo(endDate) > 0) {
            throw new IllegalArgumentException("Revise el rango de fechas (formato YYYY-MM-DD y fecha inicial <= final).");
        }
    }
}
