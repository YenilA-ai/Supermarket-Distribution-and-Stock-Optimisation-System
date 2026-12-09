package model;



import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class Inventory {

    private final String locationId;
    private final Map<String, Integer> stockLevels;

    public Inventory(String locationId) {

        if (locationId == null || locationId.isBlank()) {
            throw new IllegalArgumentException("Location ID cannot be empty.");
        }

        this.locationId = locationId;
        this.stockLevels = new HashMap<>();
    }

    public String getLocationId() {
        return locationId;
    }

    public void addStock(String productId, int quantity) {

        validateProductId(productId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        stockLevels.merge(productId, quantity, Math::addExact);
    }

    public void removeStock(String productId, int quantity) {

        validateProductId(productId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        int currentStock = getStock(productId);

        if (quantity > currentStock) {
            throw new IllegalArgumentException("Insufficient stock available.");
        }

        int remainingStock = currentStock - quantity;

        if (remainingStock == 0) {
            stockLevels.remove(productId);
        } else {
            stockLevels.put(productId, remainingStock);
        }
    }

    public void updateStock(String productId, int quantity) {

        validateProductId(productId);

        if (quantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }

        if (quantity == 0) {
            stockLevels.remove(productId);
        } else {
            stockLevels.put(productId, quantity);
        }
    }

    public int getStock(String productId) {

        validateProductId(productId);

        return stockLevels.getOrDefault(productId, 0);
    }

    public Map<String, Integer> getStockLevels() {
        return Collections.unmodifiableMap(stockLevels);
    }

    public Map<String, Integer> getProductsBelowThreshold(int threshold) {

        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative.");
        }

        Map<String, Integer> lowStockProducts = new HashMap<>();

        for (Map.Entry<String, Integer> entry : stockLevels.entrySet()) {

            if (entry.getValue() < threshold) {
                lowStockProducts.put(entry.getKey(), entry.getValue());
            }
        }

        return lowStockProducts;
    }

    private void validateProductId(String productId) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }
    }

    @Override
    public String toString() {
        return "Location ID: " + locationId
                + "\nStock Levels: " + stockLevels;
    }
}