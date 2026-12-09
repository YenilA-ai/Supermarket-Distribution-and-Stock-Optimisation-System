
package model;

public class Store {

    private final String storeId;
    private String storeName;
    private String location;

    public Store(String storeId, String storeName, String location) {

        if (storeId == null || storeId.isBlank()) {
            throw new IllegalArgumentException("Store ID cannot be empty.");
        }

        if (storeName == null || storeName.isBlank()) {
            throw new IllegalArgumentException("Store name cannot be empty.");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Store location cannot be empty.");
        }

        this.storeId = storeId;
        this.storeName = storeName;
        this.location = location;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getLocation() {
        return location;
    }

    public void setStoreName(String storeName) {

        if (storeName == null || storeName.isBlank()) {
            throw new IllegalArgumentException("Store name cannot be empty.");
        }

        this.storeName = storeName;
    }

    public void setLocation(String location) {

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Store location cannot be empty.");
        }

        this.location = location;
    }

    @Override
    public String toString() {
        return "Store ID: " + storeId
                + "\nStore Name: " + storeName
                + "\nLocation: " + location;
    }
}