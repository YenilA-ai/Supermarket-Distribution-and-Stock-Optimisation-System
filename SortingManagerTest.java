
import service.SortingManager;

import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

public class SortingManagerTest {

    public static void main(String[] args) {

        List<Map.Entry<String, Integer>> products =
                new ArrayList<>();

        products.add(new AbstractMap.SimpleEntry<>("P001", 25));
        products.add(new AbstractMap.SimpleEntry<>("P002", 70));
        products.add(new AbstractMap.SimpleEntry<>("P003", 10));
        products.add(new AbstractMap.SimpleEntry<>("P004", 45));

        List<Map.Entry<String, Integer>> descending =
                SortingManager.mergeSort(products, true);

        check(descending.get(0).getValue() == 70,
                "Sort highest demand first");

        check(descending.get(3).getValue() == 10,
                "Sort lowest demand last");

        List<Map.Entry<String, Integer>> ascending =
                SortingManager.mergeSort(products, false);

        check(ascending.get(0).getValue() == 10,
                "Sort lowest demand first");

        check(ascending.get(3).getValue() == 70,
                "Sort highest demand last");

        check(products.get(0).getValue() == 25,
                "Preserve original list");

        List<Map.Entry<String, Integer>> empty =
                SortingManager.mergeSort(new ArrayList<>(), true);

        check(empty.isEmpty(), "Handle empty list");

        System.out.println("All sorting tests passed!");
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
