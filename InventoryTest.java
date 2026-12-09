


import java.util.Map;

import model.Inventory;

public class InventoryTest {

    public static void main(String[] args) {

        Inventory inventory = new Inventory("DC001");

        inventory.addStock("P001", 100);
        inventory.addStock("P002", 50);

        check(inventory.getStock("P001") == 100,
                "Add stock");

        inventory.addStock("P001", 20);

        check(inventory.getStock("P001") == 120,
                "Increase existing stock");

        inventory.removeStock("P001", 30);

        check(inventory.getStock("P001") == 90,
                "Remove stock");

        inventory.updateStock("P002", 5);

        check(inventory.getStock("P002") == 5,
                "Update stock");

        Map<String, Integer> lowStock =
                inventory.getProductsBelowThreshold(10);

        check(lowStock.containsKey("P002"),
                "Find products below threshold");

        boolean insufficientStockHandled = false;

        try {
            inventory.removeStock("P001", 200);
        } catch (IllegalArgumentException e) {
            insufficientStockHandled = true;
        }

        check(insufficientStockHandled,
                "Handle insufficient stock");

        System.out.println("All inventory tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
