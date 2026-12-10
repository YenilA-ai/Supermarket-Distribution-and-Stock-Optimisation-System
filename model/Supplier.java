
package model;

public class Supplier {

    private final String supplierId;
    private String supplierName;
    private String email;
    private String phoneNumber;

    public Supplier(String supplierId, String supplierName,
                    String email, String phoneNumber) {

        if (supplierId == null || supplierId.isBlank()) {
            throw new IllegalArgumentException("Supplier ID cannot be empty.");
        }

        if (supplierName == null || supplierName.isBlank()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setSupplierName(String supplierName) {
        if (supplierName == null || supplierName.isBlank()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }
        this.supplierName = supplierName;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "Supplier ID: " + supplierId
                + "\nSupplier Name: " + supplierName
                + "\nEmail: " + email
                + "\nPhone Number: " + phoneNumber;
    }
}
