
import model.DemandRecord;
import service.DemandAnalysisManager;

import java.time.LocalDate;
import java.time.YearMonth;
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

        manager.addRecord(new DemandRecord(
                "S001", "P001", 12, LocalDate.of(2025, 12, 10)));

        manager.addRecord(new DemandRecord(
                "S001", "P001", 7, LocalDate.of(2026, 1, 10)));

        manager.addRecord(new DemandRecord(
                "S002", "P002", 8, LocalDate.of(2025, 12, 15)));

        Map<String, Map<Integer, Integer>> seasonalDemand =
                manager.getSeasonalDemandByProduct();

        check(seasonalDemand.get("P001").get(12) == 62,
                "Combine December demand across years");

        check(seasonalDemand.get("P001").get(1) == 7,
                "Separate January demand");

        check(seasonalDemand.get("P002").get(12) == 33,
                "Keep seasonal demand separate by product");

        DemandAnalysisManager emptyManager =
                new DemandAnalysisManager();

        check(emptyManager.getSeasonalDemandByProduct().isEmpty(),
                "Handle empty seasonal demand");

        DemandAnalysisManager unusualManager =
                new DemandAnalysisManager();

        unusualManager.addRecord(new DemandRecord(
                "S001", "P003", 10, LocalDate.of(2026, 1, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P003", 12, LocalDate.of(2026, 2, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P003", 50, LocalDate.of(2026, 3, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P004", 10, LocalDate.of(2026, 1, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P004", 12, LocalDate.of(2026, 2, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P004", 14, LocalDate.of(2026, 3, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P005", 5, LocalDate.of(2026, 1, 10)));

        unusualManager.addRecord(new DemandRecord(
                "S001", "P005", 100, LocalDate.of(2026, 2, 10)));

        Map<String, Map<YearMonth, Integer>> unusualDemand =
                unusualManager.getUnusuallyHighDemand(2.0);

        check(unusualDemand.containsKey("P003"),
                "Detect unusually high demand");

        check(unusualDemand.get("P003").get(
                YearMonth.of(2026, 3)) == 50,
                "Identify unusually high demand month");

        check(!unusualDemand.containsKey("P004"),
                "Do not flag normal demand");

        check(!unusualDemand.containsKey("P005"),
                "Ignore products with insufficient history");

        check(unusualManager.getUnusuallyHighDemand(1.5) != null,
                "Accept valid demand multiplier");

        boolean invalidMultiplierRejected = false;

        try {
            unusualManager.getUnusuallyHighDemand(1.0);
        } catch (IllegalArgumentException e) {
            invalidMultiplierRejected = true;
        }

        check(invalidMultiplierRejected,
                "Reject invalid demand multiplier");

        System.out.println("All demand analysis tests passed!");
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException("Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
