
import model.Store;
import service.InventoryManager;

import java.util.HashMap;
import java.util.Map;

public class InventoryShortageTest {

    public static void main(String[] args) {

        InventoryManager inventoryManager = new InventoryManager();

        inventoryManager.registerStore(
                new Store("S001", "London Store", "London")
        );

        inventoryManager.registerStore(
                new Store("S002", "Manchester Store", "Manchester")
        );

        inventoryManager.addStock("S001", "P001", 2);
        inventoryManager.addStock("S001", "P002", 20);
        inventoryManager.addStock("S002", "P001", 1);

        Map<String, Map<String, Integer>> demand =
                new HashMap<>();

        Map<String, Integer> londonDemand = new HashMap<>();
        londonDemand.put("P001", 50);
        londonDemand.put("P002", 60);
        londonDemand.put("P003", 70);
        londonDemand.put("P004", 10);

        Map<String, Integer> manchesterDemand = new HashMap<>();
        manchesterDemand.put("P001", 40);

        demand.put("S001", londonDemand);
        demand.put("S002", manchesterDemand);

        Map<String, Map<String, Integer>> shortages =
                inventoryManager.findHighDemandStockShortages(
                        demand, 30, 5
                );

        check(shortages.containsKey("S001"),
                "Identify London store shortage");

        check(shortages.get("S001").get("P001") == 2,
                "Identify high-demand product with low stock");

        check(shortages.get("S001").get("P003") == 0,
                "Identify product with no available stock");

        check(!shortages.get("S001").containsKey("P002"),
                "Exclude products with sufficient stock");

        check(!shortages.get("S001").containsKey("P004"),
                "Exclude products with low demand");

        check(shortages.get("S002").get("P001") == 1,
                "Analyse another store separately");

        check(inventoryManager.findHighDemandStockShortages(
                new HashMap<>(), 30, 5
        ).isEmpty(), "Handle empty demand data");

        boolean invalidThresholdRejected = false;

        try {
            inventoryManager.findHighDemandStockShortages(
                    demand, -1, 5
            );
        } catch (IllegalArgumentException e) {
            invalidThresholdRejected = true;
        }

        check(invalidThresholdRejected,
                "Reject negative demand threshold");

        System.out.println("All inventory shortage tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
