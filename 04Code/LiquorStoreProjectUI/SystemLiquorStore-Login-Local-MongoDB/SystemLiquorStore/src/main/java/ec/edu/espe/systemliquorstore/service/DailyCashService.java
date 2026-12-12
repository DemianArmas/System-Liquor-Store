package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.List;

public class DailyCashService {
    private final StoreData data;

    public DailyCashService(StoreData data) {
        this.data = data;
    }

    public DailyCashRecord openCash(LocalDate date, double openingCash) {
        if (findByDate(date) != null) {
            throw new BusinessRuleException("Ya existe un registro de caja abierta para la fecha " + date + ".");
        }
        DailyCashRecord record = new DailyCashRecord(date, openingCash);
        data.getCashRecords().add(record);
        return record;
    }

    public DailyCashRecord findByDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        for (DailyCashRecord record : data.getCashRecords()) {
            if (record.getDate().equals(date)) {
                return record;
            }
        }
        return null;
    }

    public CashExpense addExpense(LocalDate date, String description, double amount) {
        DailyCashRecord record = requireRecord(date);
        return record.addExpense(description, amount);
    }

    public void recordCount(LocalDate date, double countedCash) {
        DailyCashRecord record = requireRecord(date);
        record.recordCount(countedCash);
    }

    public double calculateExpectedCash(LocalDate date) {
        DailyCashRecord record = requireRecord(date);
        return record.calculateExpectedCash(data.getSales(), data.getPayments());
    }

    public double calculateDifference(LocalDate date) {
        DailyCashRecord record = requireRecord(date);
        return record.calculateDifference(data.getSales(), data.getPayments());
    }

    public double getCashSalesTotalForDate(LocalDate date) {
        double total = 0.0;
        for (Sale sale : data.getSales()) {
            if (sale.isCompleted() && "CASH".equals(sale.getPaymentType()) && sale.getDate().equals(date)) {
                total += sale.getTotalAmount();
            }
        }
        return Validation.roundMoney(total);
    }

    public double getCustomerPaymentsTotalForDate(LocalDate date) {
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

    private DailyCashRecord requireRecord(LocalDate date) {
        DailyCashRecord record = findByDate(date);
        if (record == null) {
            throw new BusinessRuleException("No existe una caja abierta para la fecha " + date + ".");
        }
        return record;
    }
}
