package model;
public class Supplier {
    private String supplierId;
    private String supplierName;
    private String contactEmail;

    public Supplier(String supplierId, String supplierName, String contactEmail) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.contactEmail = contactEmail;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    @Override
    public String toString() {
        return supplierId + " - " + supplierName + " (" + contactEmail + ")";
    }
}