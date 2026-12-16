package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CustomerService {
    private final StoreData data;
    private final StoreService storeService;
    private int lastAssignedCustomerId;
    private int lastAssignedPaymentId;

    public CustomerService(StoreData data, StoreService storeService) {
        this.data = data;
        this.storeService = storeService;
    }

    public Customer registerCustomer(String name) {
        return registerCustomer(name, null);
    }

    public Customer registerCustomer(String name, String cedula) {
        int customerId = Identifiers.nextAfter(IntStream.of(storeService.highestCustomerId(), lastAssignedCustomerId));
        Customer customer = new Customer(customerId, name, cedula);
        storeService.addCustomer(customer);
        lastAssignedCustomerId = customerId;
        return customer;
    }

    public void updateCustomer(int customerId, String name) {
        storeService.updateCustomer(customerId, name);
    }

    public void updateCustomer(int customerId, String name, String cedula) {
        storeService.updateCustomer(customerId, name, cedula);
    }

    public void deleteCustomer(int customerId) {
        storeService.deleteCustomer(customerId);
    }

    public List<Customer> getCustomers() {
        return List.copyOf(storeService.getCustomers());
    }

    public Customer findCustomer(int customerId) {
        return storeService.findCustomer(customerId);
    }

    public double getOutstandingBalance(int customerId) {
        Customer customer = requireCustomer(customerId);
        return customer.getOutstandingBalance(data.getSales(), data.getPayments());
    }

    public CustomerPayment registerPayment(int customerId, LocalDate date, double amount) {
        Customer customer = requireCustomer(customerId);
        IntStream storedPaymentIds = data.getPayments().stream().mapToInt(CustomerPayment::getPaymentId);
        int paymentId = Identifiers.nextAfter(IntStream.concat(storedPaymentIds, IntStream.of(lastAssignedPaymentId)));
        CustomerPayment payment = customer.createPayment(paymentId, date, amount);
        customer.registerPayment(payment, data.getSales(), data.getPayments());
        lastAssignedPaymentId = paymentId;
        return payment;
    }

    public List<CustomerPayment> getPayments() {
        return List.copyOf(data.getPayments());
    }

    public List<CustomerPayment> getPaymentsByCustomer(int customerId) {
        return data.getPayments().stream()
                .filter(payment -> payment.getCustomerId() == customerId)
                .collect(Collectors.toList());
    }

    private Customer requireCustomer(int customerId) {
        Customer customer = storeService.findCustomer(customerId);
        if (customer == null) {
            throw new BusinessRuleException("El cliente no existe.");
        }
        return customer;
    }
}
