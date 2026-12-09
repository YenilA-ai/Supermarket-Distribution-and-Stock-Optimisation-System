package model;

public class Product {

    private final String productId;
    private String productName;
    private String category;
    private double unitPrice;

    public Product(String productId, String productName,
                   String category, double unitPrice) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        if (unitPrice < 0 || !Double.isFinite(unitPrice)) {
            throw new IllegalArgumentException("Invalid product price.");
        }

        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        this.productName = productName;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0 || !Double.isFinite(unitPrice)) {
            throw new IllegalArgumentException("Invalid product price.");
        }
        this.unitPrice = unitPrice;
    }

    @Override
    public String toString() {
        return "Product ID: " + productId
                + "\nProduct Name: " + productName
                + "\nCategory: " + category
                + "\nUnit Price: £" + String.format("%.2f", unitPrice);
    }
}