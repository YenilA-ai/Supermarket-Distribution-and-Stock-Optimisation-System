package model;

import java.time.LocalDate;

public class DemandRecord {

    private final String storeId;
    private final String productId;
    private final int quantitySold;
    private final LocalDate saleDate;

    public DemandRecord(
            String storeId,
            String productId,
            int quantitySold,
            LocalDate saleDate) {

        if (storeId == null || storeId.isBlank()) {
            throw new IllegalArgumentException("Store ID cannot be empty.");
        }

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }

        if (quantitySold <= 0) {
            throw new IllegalArgumentException("Quantity sold must be positive.");
        }

        if (saleDate == null) {
            throw new IllegalArgumentException("Sale date cannot be null.");
        }

        this.storeId = storeId;
        this.productId = productId;
        this.quantitySold = quantitySold;
        this.saleDate = saleDate;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    @Override
    public String toString() {
        return "Store ID: " + storeId
                + "\nProduct ID: " + productId
                + "\nQuantity Sold: " + quantitySold
                + "\nSale Date: " + saleDate;
    }
}