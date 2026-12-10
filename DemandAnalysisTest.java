
import model.DemandRecord;
import service.DemandAnalysisManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DemandAnalysisTest {

    public static void main(String[] args) {

        DemandAnalysisManager manager = new DemandAnalysisManager();

        manager.addRecord(new DemandRecord(
                "S001", "P001", 20, LocalDate.of(2026, 12, 1)));

        manager.addRecord(new DemandRecord(
                "S001", "P002", 15, LocalDate.of(2026, 12, 2)));

        manager.addRecord(new DemandRecord(
                "S002", "P001", 30, LocalDate.of(2026, 12, 3)));

        manager.addRecord(new DemandRecord(
                "S002", "P002", 10, LocalDate.of(2026, 12, 5)));

        check(manager.getRecordCount() == 4, "Record count");

        Map<String, Integer> productDemand =
                manager.getProductDemand();

        check(productDemand.get("P001") == 50, "Product demand");
        check(productDemand.get("P002") == 25, "Second product demand");

        check(manager.getStoreDemand().get("S001") == 35,
                "Store demand");

        check(manager.getDemandBetweenDates(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3)
        ).get("P001") == 50, "Demand between dates");

        check(manager.getTopSellingProducts().get(0)
                .getKey().equals("P001"), "Top selling product");

        List<Map.Entry<String, Integer>> lowDemand =
                manager.getLowDemandProducts(25);

        check(lowDemand.size() == 1
                && lowDemand.get(0).getKey().equals("P002"),
                "Low demand products");

        List<Map.Entry<String, Integer>> highDemandStores =
                manager.getHighDemandStores(40);

        check(highDemandStores.size() == 1
                && highDemandStores.get(0).getKey().equals("S002"),
                "High demand stores");

        System.out.println("All demand analysis tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
