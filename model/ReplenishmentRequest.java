
package model;

import java.time.LocalDateTime;

public class ReplenishmentRequest {

    private final String requestId;
    private final String storeId;
    private final String productId;
    private final int quantityRequired;
    private final int currentStockLevel;
    private final RequestPriority priority;
    private final LocalDateTime requestDateTime;
    private final double expectedDemand;
    private final LocalDateTime deliveryDeadline;

    public ReplenishmentRequest(
            String requestId,
            String storeId,
            String productId,
            int quantityRequired,
            int currentStockLevel,
            RequestPriority priority,
            LocalDateTime requestDateTime,
            double expectedDemand,
            LocalDateTime deliveryDeadline) {

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("Request ID cannot be empty.");
        }

        if (storeId == null || storeId.isBlank()) {
            throw new IllegalArgumentException("Store ID cannot be empty.");
        }

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }

        if (quantityRequired <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive.");
        }

        if (currentStockLevel < 0) {
            throw new IllegalArgumentException("Stock level cannot be negative.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null.");
        }

        if (requestDateTime == null || deliveryDeadline == null) {
            throw new IllegalArgumentException("Request dates cannot be null.");
        }

        if (deliveryDeadline.isBefore(requestDateTime)) {
            throw new IllegalArgumentException("Delivery deadline is invalid.");
        }

        if (expectedDemand < 0 || !Double.isFinite(expectedDemand)) {
            throw new IllegalArgumentException("Expected demand is invalid.");
        }

        this.requestId = requestId;
        this.storeId = storeId;
        this.productId = productId;
        this.quantityRequired = quantityRequired;
        this.currentStockLevel = currentStockLevel;
        this.priority = priority;
        this.requestDateTime = requestDateTime;
        this.expectedDemand = expectedDemand;
        this.deliveryDeadline = deliveryDeadline;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantityRequired() {
        return quantityRequired;
    }

    public int getCurrentStockLevel() {
        return currentStockLevel;
    }

    public RequestPriority getPriority() {
        return priority;
    }

    public LocalDateTime getRequestDateTime() {
        return requestDateTime;
    }

    public double getExpectedDemand() {
        return expectedDemand;
    }

    public LocalDateTime getDeliveryDeadline() {
        return deliveryDeadline;
    }

    @Override
    public String toString() {
        return "Request ID: " + requestId
                + "\nStore ID: " + storeId
                + "\nProduct ID: " + productId
                + "\nQuantity Required: " + quantityRequired
                + "\nCurrent Stock: " + currentStockLevel
                + "\nPriority: " + priority
                + "\nExpected Demand: " + expectedDemand
                + "\nRequest Date: " + requestDateTime
                + "\nDelivery Deadline: " + deliveryDeadline;
    }
}
