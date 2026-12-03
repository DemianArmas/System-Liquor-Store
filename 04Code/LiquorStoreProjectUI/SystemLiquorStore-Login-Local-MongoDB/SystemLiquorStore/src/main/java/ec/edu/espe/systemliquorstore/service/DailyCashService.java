package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.List;

public class DailyCashService {
    private final StoreData data;

    public DailyCashService(StoreData data) {
        this.data = data;
    }

    public DailyCashRecord openCash(String date, double openingCash) {
        if (findByDate(date) != null) {
            throw new BusinessRuleException("Ya existe un registro de caja abierta para la fecha " + date + ".");
        }
        DailyCashRecord record = new DailyCashRecord(date, openingCash);
        data.getCashRecords().add(record);
        return record;
    }

    public DailyCashRecord findByDate(String date) {
        if (date == null) {
            return null;
        }
        String trimmed = date.trim();
        for (DailyCashRecord record : data.getCashRecords()) {
            if (record.getDate().equals(trimmed)) {
                return record;
            }
        }
        return null;
    }

    public CashExpense addExpense(String date, String description, double amount) {
        DailyCashRecord record = requireRecord(date);
        return record.addExpense(description, amount);
    }

    public void recordCount(String date, double countedCash) {
        DailyCashRecord record = requireRecord(date);
        record.recordCount(countedCash);
    }

    public double calculateExpectedCash(String date) {
        DailyCashRecord record = requireRecord(date);
        return record.calculateExpectedCash(data.getSales(), data.getPayments());
    }

    public double calculateDifference(String date) {
        DailyCashRecord record = requireRecord(date);
        return record.calculateDifference(data.getSales(), data.getPayments());
    }

    public double getCashSalesTotalForDate(String date) {
        double total = 0.0;
        for (Sale sale : data.getSales()) {
            if (sale.isCompleted() && "CASH".equals(sale.getPaymentType()) && sale.getDate().equals(date)) {
                total += sale.getTotalAmount();
            }
        }
        return Validation.roundMoney(total);
    }

    public double getCustomerPaymentsTotalForDate(String date) {
        double total = 0.0;
        for (CustomerPayment payment : data.getPayments()) {
            if (payment.getDate().equals(date)) {
                total += payment.getAmount();
            }
        }
        return Validation.roundMoney(total);
    }

    public List<DailyCashRecord> getRecords() {
        return List.copyOf(data.getCashRecords());
    }

    private DailyCashRecord requireRecord(String date) {
        DailyCashRecord record = findByDate(date);
        if (record == null) {
            throw new BusinessRuleException("No existe una caja abierta para la fecha " + date + ".");
        }
        return record;
    }
}
