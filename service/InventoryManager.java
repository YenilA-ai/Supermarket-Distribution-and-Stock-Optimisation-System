
package service;

import model.Inventory;
import model.Store;
import model.DistributionCentre;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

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
