
import model.Store;
import model.DistributionCentre;
import service.InventoryManager;

import java.util.Map;

public class InventoryManagerSearchTest {

    public static void main(String[] args) {

        InventoryManager manager = new InventoryManager();

        Store store1 = new Store(
                "S001", "Twickenham Store", "Twickenham"
        );

        Store store2 = new Store(
                "S002", "Kingston Store", "Kingston"
        );

        DistributionCentre centre1 = new DistributionCentre(
                "DC001", "London Distribution Centre", "London"
        );

        manager.registerStore(store1);
        manager.registerStore(store2);
        manager.registerDistributionCentre(centre1);

        manager.addStock("S001", "P001", 20);
        manager.addStock("S002", "P001", 5);
        manager.addStock("DC001", "P001", 100);

        manager.addStock("S001", "P002", 3);
        manager.addStock("S002", "P002", 2);
        manager.addStock("DC001", "P002", 8);

        Map<String, Integer> productResults =
                manager.searchProduct("P001");

        check(
                productResults.size() == 3
                        && productResults.get("S001") == 20
                        && productResults.get("S002") == 5
                        && productResults.get("DC001") == 100,
                "Search product across all locations"
        );

        Map<String, Integer> centreResults =
                manager.findDistributionCentresHoldingProduct("P001");

        check(
                centreResults.size() == 1
                        && centreResults.get("DC001") == 100,
                "Find distribution centres holding products"
        );

        Map<String, Map<String, Integer>> lowStockResults =
                manager.findProductsBelowThreshold(10);

        check(
                lowStockResults.get("S001") != null
                        && lowStockResults.get("S002") != null
                        && lowStockResults.get("DC001") != null,
                "Find locations containing low-stock products"
        );

        check(
                lowStockResults.get("S001").get("P002") != null
                        && lowStockResults.get("S002").get("P002") != null
                        && lowStockResults.get("DC001").get("P002") != null
                        && lowStockResults.get("S001").get("P002") == 3
                        && lowStockResults.get("S002").get("P002") == 2
                        && lowStockResults.get("DC001").get("P002") == 8,
                "Check low-stock quantities"
        );

        Map<String, Integer> missingProduct =
                manager.searchProduct("P999");

        check(
                missingProduct.isEmpty(),
                "Handle products with no available stock"
        );

        System.out.println("All inventory search tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException(
                    "Test failed: " + testName
            );
        }

        System.out.println("PASSED: " + testName);
    }
}
