package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.persistence.CustomerRepository;
import ec.edu.espe.systemliquorstore.persistence.OperationsRepository;
import ec.edu.espe.systemliquorstore.util.Formatting;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class CustomerService {
    private final StoreData data;
    private final CustomerRepository customerRepository;
    private final OperationsRepository operations;
    private int lastAssignedCustomerId;
    private int lastAssignedPaymentId;

    public CustomerService(StoreData data) {
        this(data, null, null);
    }

    public CustomerService(StoreData data, CustomerRepository customerRepository, OperationsRepository operations) {
        this.data = Objects.requireNonNull(data);
        this.customerRepository = customerRepository;
        this.operations = operations;
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(data.getCustomers());
    }

    int highestCustomerId() {
        int stored = data.getCustomers().stream().mapToInt(Customer::getCustomerId).max().orElse(0);
        return customerRepository == null ? stored : Math.max(stored, customerRepository.highestCustomerId());
    }

    public Customer findCustomer(int id) {
        for (Customer customer : data.getCustomers()) {
            if (customer.getCustomerId() == id) {
                return customer;
            }
        }
        return null;
    }

    public void addCustomer(Customer customer) {
        if (customer == null || !customer.isValid()) {
            throw new IllegalArgumentException("Check customer details.");
        }
        if (findCustomer(customer.getCustomerId()) != null) {
            throw new BusinessRuleException("Customer ID already exists.");
        }
        checkUniqueNationalId(customer);
        if (customerRepository != null) {
            customerRepository.insert(customer);
        }
        data.addCustomer(customer);
    }

    public void updateCustomer(int id, String name) {
        updateCustomer(id, name, null);
    }

    public void updateCustomer(int id, String name, String nationalId) {
        Customer customer = findCustomer(id);
        if (customer == null) {
            throw new BusinessRuleException("Customer not found.");
        }
        Customer updated = new Customer(id, name, nationalId == null ? customer.getNationalId() : nationalId);
        checkUniqueNationalId(updated);
        if (customerRepository != null) {
            customerRepository.update(updated);
        }
        customer.setName(updated.getName());
        customer.setNationalId(updated.getNationalId());
    }

    private void checkUniqueNationalId(Customer customer) {
        String nationalId = customer.getNationalId();
        if (!nationalId.isEmpty() && data.getCustomers().stream().anyMatch(existing ->
                existing.getCustomerId() != customer.getCustomerId() && nationalId.equals(existing.getNationalId()))) {
            throw new BusinessRuleException("This national ID is already registered.");
        }
    }

    public void deleteCustomer(int id) {
        Customer customer = findCustomer(id);
        if (customer == null) {
            throw new BusinessRuleException("Customer not found.");
        }
        for (Sale sale : data.getSales()) {
            if (sale.getCustomerId() == id) {
                throw new BusinessRuleException("Cannot delete a customer with sales.");
            }
        }
        for (CustomerPayment payment : data.getPayments()) {
            if (payment.getCustomerId() == id) {
                throw new BusinessRuleException("Cannot delete a customer with payments.");
            }
        }
        if (customerRepository != null) {
            customerRepository.delete(id);
        }
        data.removeCustomer(customer);
    }
    public Customer registerCustomer(String name) {
        return registerCustomer(name, null);
    }

    public Customer registerCustomer(String name, String nationalId) {
        int customerId = Identifiers.nextAfter(IntStream.of(highestCustomerId(), lastAssignedCustomerId));
        Customer customer = new Customer(customerId, name, nationalId);
        addCustomer(customer);
        lastAssignedCustomerId = customerId;
        return customer;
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
        return registerPayment(customerId, payment);
    }

    public CustomerPayment registerPayment(int customerId, CustomerPayment payment) {
        validatePayment(requireCustomer(customerId), payment, data.getSales(), data.getPayments());
        if (operations != null) {
            operations.insertPayment(payment);
        }
        data.addPayment(payment);
        lastAssignedPaymentId = Math.max(lastAssignedPaymentId, payment.getPaymentId());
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
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            throw new BusinessRuleException("Customer not found.");
        }
        return customer;
    }

    public CustomerPayment findPayment(int id) {
        return data.getPayments().stream().filter(payment -> payment.getPaymentId() == id)
                .findFirst().orElseThrow(() -> new BusinessRuleException("Payment not found."));
    }

    public CustomerPayment updatePayment(int id, LocalDate date, double amount) {
        CustomerPayment previous = findPayment(id);
        Customer customer = requireCustomer(previous.getCustomerId());
        CustomerPayment next = customer.createPayment(id, date, amount);
        List<CustomerPayment> otherPayments = new ArrayList<>(data.getPayments());
        otherPayments.remove(previous);
        validatePayment(customer, next, data.getSales(), otherPayments);
        if (operations != null) {
            operations.updatePayment(previous, next);
        }
        data.replacePayment(previous, next);
        return next;
    }

    public void deletePayment(int id) {
        CustomerPayment payment = findPayment(id);
        if (operations != null) {
            operations.deletePayment(payment);
        }
        data.removePayment(payment);
    }

    private void validatePayment(Customer customer, CustomerPayment payment, List<Sale> sales,
            List<CustomerPayment> payments) {
        if (payment == null || !payment.isValid() || payment.getCustomerId() != customer.getCustomerId()) {
            throw new IllegalArgumentException("Select a valid payment for this customer.");
        }
        if (payments.stream().anyMatch(existing -> existing.getPaymentId() == payment.getPaymentId())) {
            throw new IllegalArgumentException("Payment ID already exists.");
        }
        double balance = customer.getOutstandingBalance(sales, payments);
        if (payment.getAmount() > balance) {
            throw new IllegalArgumentException("Payment cannot exceed the outstanding balance of "
                    + Formatting.money(balance) + ".");
        }
    }
}
