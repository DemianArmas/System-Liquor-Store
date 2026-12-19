package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;

public class Supplier {
    private int supplierId;
    private String name;
    private String contact;

    public Supplier(int supplierId, String name, String contact) {
        this.supplierId = supplierId;
        this.name = name == null ? "" : name.trim();
        this.contact = contact == null ? "" : contact.trim();
        if (this.supplierId <= 0 || !Validation.isText(this.name)
                || !Validation.isText(this.contact)) {
            throw new IllegalArgumentException("Check supplier ID, name and contact.");
        }
    }

    public PurchaseOrder createPurchaseOrder(int id, LocalDate date) {
        return new PurchaseOrder(id, supplierId, date);
    }

    public boolean isValid() {
        return supplierId > 0 && Validation.isText(name) && Validation.isText(contact);
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!Validation.isText(name)) {
            throw new IllegalArgumentException("Enter a supplier name.");
        }
        this.name = name.trim();
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        if (!Validation.isText(contact)) {
            throw new IllegalArgumentException("Enter supplier contact details.");
        }
        this.contact = contact.trim();
    }
}
