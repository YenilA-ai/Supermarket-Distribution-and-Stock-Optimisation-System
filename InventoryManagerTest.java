
import model.Store;
import model.DistributionCentre;
import service.InventoryManager;

public class InventoryManagerTest {

    public static void main(String[] args) {

        InventoryManager manager = new InventoryManager();

        Store store1 = new Store("S001", "Twickenham Store", "Twickenham");
        Store store2 = new Store("S002", "Kingston Store", "Kingston");

        DistributionCentre centre1 = new DistributionCentre(
                "DC001", "London Distribution Centre", "London");

        manager.registerStore(store1);
        manager.registerStore(store2);
        manager.registerDistributionCentre(centre1);

        check(manager.getStores().size() == 2,
                "Register multiple stores");

        check(manager.getDistributionCentres().size() == 1,
                "Register distribution centre");

        manager.addStock("S001", "P001", 100);
        manager.addStock("S002", "P001", 50);
        manager.addStock("DC001", "P001", 500);

        check(manager.getStock("S001", "P001") == 100,
                "Add stock to first store");

        check(manager.getStock("S002", "P001") == 50,
                "Add stock to second store");

        check(manager.getStock("DC001", "P001") == 500,
                "Add stock to distribution centre");

        check(manager.getStock("S001", "P001") !=
                        manager.getStock("S002", "P001"),
                "Maintain separate stock records");

        manager.removeStock("DC001", "P001", 100);

        check(manager.getStock("DC001", "P001") == 400,
                "Remove stock from distribution centre");

        check(manager.getStock("S001", "P001") == 100,
                "Keep other locations unchanged");

        boolean duplicateHandled = false;

        try {
            manager.registerStore(
                    new Store("S001", "Duplicate Store", "London"));
        } catch (IllegalArgumentException e) {
            duplicateHandled = true;
        }

        check(duplicateHandled,
                "Prevent duplicate location registration");

        System.out.println("All inventory manager tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
