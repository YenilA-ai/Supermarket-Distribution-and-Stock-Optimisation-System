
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

        LocalDateTime now = LocalDateTime.now();

        inventoryManager.addStock("DC001", "P001", 100);

        ReplenishmentRequest fullRequest = new ReplenishmentRequest(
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

        requestManager.addRequest(fullRequest);

        Map<String, Integer> fullResults =
                requestManager.processPendingRequests(inventoryManager);

        check(fullResults.get("R001") == 50,
                "Full stock allocation");
        check(inventoryManager.getStock("DC001", "P001") == 50,
                "Distribution centre stock update");
        check(inventoryManager.getStock("S001", "P001") == 50,
                "Store stock update");

        inventoryManager.addStock("DC001", "P002", 30);

        ReplenishmentRequest partialRequest = new ReplenishmentRequest(
                "R002",
                "S001",
                "P002",
                50,
                5,
                RequestPriority.MEDIUM,
                now,
                60,
                now.plusDays(3)
        );

        requestManager.addRequest(partialRequest);

        Map<String, Integer> partialResults =
                requestManager.processPendingRequests(inventoryManager);

        check(partialResults.get("R002") == 30,
                "Allocate available stock partially");
        check(inventoryManager.getStock("DC001", "P002") == 0,
                "Update distribution centre after partial allocation");
        check(inventoryManager.getStock("S001", "P002") == 30,
                "Update store after partial allocation");
        check(requestManager.getRequestCount() == 1,
                "Keep partially fulfilled request pending");

        inventoryManager.addStock("DC001", "P002", 20);

        Map<String, Integer> remainingResults =
                requestManager.processPendingRequests(inventoryManager);

        check(remainingResults.get("R002") == 20,
                "Allocate remaining requested stock");
        check(inventoryManager.getStock("S001", "P002") == 50,
                "Complete store stock allocation");
        check(inventoryManager.getStock("DC001", "P002") == 0,
                "Update centre after final allocation");
        check(requestManager.getRequestCount() == 0,
                "Remove completed request");

        System.out.println("All replenishment allocation tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
