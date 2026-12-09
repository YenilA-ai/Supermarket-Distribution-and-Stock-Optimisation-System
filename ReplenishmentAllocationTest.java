
import service.InventoryManager;
import service.ReplenishmentRequestManager;
import java.time.LocalDateTime;
import java.util.Map;

import model.DistributionCentre;
import model.ReplenishmentRequest;
import model.RequestPriority;
import model.Store;

public class ReplenishmentAllocationTest {

    public static void main(String[] args) {

        InventoryManager inventoryManager = new InventoryManager();
        ReplenishmentRequestManager requestManager =
                new ReplenishmentRequestManager();

        Store store = new Store("S001", "Twickenham Store", "Twickenham");
        DistributionCentre centre = new DistributionCentre(
                "DC001", "London Distribution Centre", "London");

        inventoryManager.registerStore(store);
        inventoryManager.registerDistributionCentre(centre);

        inventoryManager.addStock("DC001", "P001", 100);

        LocalDateTime now = LocalDateTime.now();

        ReplenishmentRequest request = new ReplenishmentRequest(
                "R001",
                "S001",
                "P001",
                50,
                10,
                RequestPriority.HIGH,
                now,
                80,
                now.plusDays(2)
        );

        requestManager.addRequest(request);

        Map<String, Integer> results =
                requestManager.processPendingRequests(inventoryManager);

        check(results.get("R001") == 50, "Full stock allocation");
        check(inventoryManager.getStock("DC001", "P001") == 50,
                "Distribution centre stock update");
        check(inventoryManager.getStock("S001", "P001") == 50,
                "Store stock update");

        System.out.println("All replenishment allocation tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}