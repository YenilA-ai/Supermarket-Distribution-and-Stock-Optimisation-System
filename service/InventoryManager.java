
package service;

import model.Inventory;
import model.Store;
import model.DistributionCentre;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.LinkedHashMap;

public class InventoryManager {

    private final Map<String, Store> stores;
    private final Map<String, DistributionCentre> distributionCentres;
    private final Map<String, Inventory> inventories;

    public InventoryManager() {
        stores = new HashMap<>();
        distributionCentres = new HashMap<>();
        inventories = new HashMap<>();
    }

    public void registerStore(Store store) {

        if (store == null) {
            throw new IllegalArgumentException("Store cannot be null.");
        }

        String storeId = store.getStoreId();

        if (inventories.containsKey(storeId)) {
            throw new IllegalArgumentException("Location already registered.");
        }

        stores.put(storeId, store);
        inventories.put(storeId, new Inventory(storeId));
    }

    public void registerDistributionCentre(DistributionCentre centre) {

        if (centre == null) {
            throw new IllegalArgumentException("Distribution centre cannot be null.");
        }

        String centreId = centre.getCentreId();

        if (inventories.containsKey(centreId)) {
            throw new IllegalArgumentException("Location already registered.");
        }

        distributionCentres.put(centreId, centre);
        inventories.put(centreId, new Inventory(centreId));
    }

    public void addStock(String locationId, String productId, int quantity) {
        getInventory(locationId).addStock(productId, quantity);
    }

    public void removeStock(String locationId, String productId, int quantity) {
        getInventory(locationId).removeStock(productId, quantity);
    }

    public void updateStock(String locationId, String productId, int quantity) {
        getInventory(locationId).updateStock(productId, quantity);
    }

    public int getStock(String locationId, String productId) {
        return getInventory(locationId).getStock(productId);
    }

    public Inventory getInventory(String locationId) {

        if (locationId == null || locationId.isBlank()) {
            throw new IllegalArgumentException("Location ID cannot be empty.");
        }

        Inventory inventory = inventories.get(locationId);

        if (inventory == null) {
            throw new IllegalArgumentException("Location not found.");
        }

        return inventory;
    }

    public Map<String, Integer> searchProduct(String productId) {

        validateProductId(productId);

        Map<String, Integer> results = new LinkedHashMap<>();

        for (Map.Entry<String, Inventory> entry : inventories.entrySet()) {

            int quantity = entry.getValue().getStock(productId);

            if (quantity > 0) {
                results.put(entry.getKey(), quantity);
            }
        }

        return Collections.unmodifiableMap(results);
    }

    public Map<String, Integer> findDistributionCentresHoldingProduct(
            String productId) {

        validateProductId(productId);

        Map<String, Integer> results = new LinkedHashMap<>();

        for (String centreId : distributionCentres.keySet()) {

            int quantity = getInventory(centreId).getStock(productId);

            if (quantity > 0) {
                results.put(centreId, quantity);
            }
        }

        return Collections.unmodifiableMap(results);
    }

    public Map<String, Map<String, Integer>> findProductsBelowThreshold(
            int threshold) {

        if (threshold < 0) {
            throw new IllegalArgumentException(
                    "Threshold cannot be negative.");
        }

        Map<String, Map<String, Integer>> results =
                new LinkedHashMap<>();

        for (Map.Entry<String, Inventory> entry : inventories.entrySet()) {

            Map<String, Integer> lowStock =
                    entry.getValue().getProductsBelowThreshold(threshold);

            if (!lowStock.isEmpty()) {
                results.put(
                        entry.getKey(),
                        Collections.unmodifiableMap(lowStock)
                );
            }
        }

        return Collections.unmodifiableMap(results);
    }

    public Map<String, Map<String, Integer>> findHighDemandStockShortages(
            Map<String, Map<String, Integer>> storeProductDemand,
            int minimumDemand,
            int stockThreshold) {

        if (storeProductDemand == null) {
            throw new IllegalArgumentException(
                    "Store demand data cannot be null.");
        }

        if (minimumDemand < 0 || stockThreshold < 0) {
            throw new IllegalArgumentException(
                    "Demand and stock thresholds cannot be negative.");
        }

        Map<String, Map<String, Integer>> results =
                new LinkedHashMap<>();

        for (String storeId : stores.keySet()) {

            Map<String, Integer> productDemand =
                    storeProductDemand.get(storeId);

            if (productDemand == null) {
                continue;
            }

            Map<String, Integer> shortages = new LinkedHashMap<>();

            for (Map.Entry<String, Integer> entry :
                    productDemand.entrySet()) {

                String productId = entry.getKey();
                int demand = entry.getValue();
                int currentStock = getStock(storeId, productId);

                if (demand >= minimumDemand
                        && currentStock <= stockThreshold) {

                    shortages.put(productId, currentStock);
                }
            }

            if (!shortages.isEmpty()) {
                results.put(
                        storeId,
                        Collections.unmodifiableMap(shortages)
                );
            }
        }

        return Collections.unmodifiableMap(results);
    }

    private void validateProductId(String productId) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID cannot be empty.");
        }
    }

    public Map<String, Store> getStores() {
        return Collections.unmodifiableMap(stores);
    }

    public Map<String, DistributionCentre> getDistributionCentres() {
        return Collections.unmodifiableMap(distributionCentres);
    }

    public Map<String, Inventory> getInventories() {
        return Collections.unmodifiableMap(inventories);
    }
}
