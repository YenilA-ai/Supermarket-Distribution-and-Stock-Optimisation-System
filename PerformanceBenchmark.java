
import model.DemandRecord;
import model.Store;
import service.DemandAnalysisManager;
import service.InventoryManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

public class PerformanceBenchmark {

    private static volatile long resultSink;

    private static final int[] DATASET_SIZES = {
            100, 1000, 10000, 50000
    };

    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 7;
    private static final int OPERATIONS_PER_BATCH = 20;

    public static void main(String[] args) {

        System.out.println("SUPERMARKET PERFORMANCE BENCHMARK");
        System.out.println("---------------------------------");
        System.out.println("Median execution times in milliseconds.");
        System.out.println();

        for (int size : DATASET_SIZES) {

            int storeCount = (int) Math.ceil(Math.sqrt(size));
            int productCount = storeCount;

            System.out.println("Demand records: " + size);
            System.out.println("Stores: " + storeCount);
            System.out.println("Products per store: " + productCount);
            System.out.println(
                    "Inventory entries: "
                            + storeCount * productCount
            );

            DemandAnalysisManager demandManager =
                    createDemandData(size, storeCount, productCount);

            InventoryManager inventoryManager =
                    createInventoryData(storeCount, productCount);

            Map<String, Map<String, Integer>> storeDemand =
                    demandManager.getStoreProductDemand();

            runBenchmark(
                    "Product demand aggregation",
                    () -> demandManager.getProductDemand().size()
            );

            runBenchmark(
                    "Seasonal demand analysis",
                    () -> demandManager.getSeasonalDemandByProduct().size()
            );

            runBenchmark(
                    "Unusual demand detection",
                    () -> demandManager.getUnusuallyHighDemand(2.0).size()
            );

            runBenchmark(
                    "Inventory product search",
                    () -> inventoryManager.searchProduct("P0001").size()
            );

            runBenchmark(
                    "Stock shortage detection",
                    () -> countShortages(
                            inventoryManager.findHighDemandStockShortages(
                                    storeDemand, 100, 5
                            )
                    )
            );

            System.out.println();
        }

        System.out.println("Benchmark completed.");
        System.out.println("Result checksum: " + resultSink);
    }

    private static DemandAnalysisManager createDemandData(
            int size,
            int storeCount,
            int productCount) {

        DemandAnalysisManager manager =
                new DemandAnalysisManager();

        for (int i = 0; i < size; i++) {

            int storeIndex = i % storeCount;

            int productIndex =
                    (i * 31 + i / storeCount) % productCount;

            String storeId =
                    String.format("S%03d", storeIndex);

            String productId =
                    String.format("P%04d", productIndex);

            int quantity = 1 + (i % 20);

            LocalDate saleDate = LocalDate.of(
                    2025,
                    (i % 12) + 1,
                    (i % 28) + 1
            );

            manager.addRecord(
                    new DemandRecord(
                            storeId,
                            productId,
                            quantity,
                            saleDate
                    )
            );
        }

        return manager;
    }

    private static InventoryManager createInventoryData(
            int storeCount,
            int productCount) {

        InventoryManager manager =
                new InventoryManager();

        for (int store = 0; store < storeCount; store++) {

            String storeId =
                    String.format("S%03d", store);

            manager.registerStore(
                    new Store(
                            storeId,
                            "Benchmark Store " + store,
                            "Test Location"
                    )
            );

            for (int product = 0;
                    product < productCount;
                    product++) {

                String productId =
                        String.format("P%04d", product);

                int stock = product % 10 == 0 ? 2 : 20;

                manager.addStock(
                        storeId,
                        productId,
                        stock
                );
            }
        }

        return manager;
    }

    private static void runBenchmark(
            String operationName,
            LongSupplier operation) {

        for (int i = 0; i < WARMUP_RUNS; i++) {

            for (int j = 0; j < OPERATIONS_PER_BATCH; j++) {
                resultSink += operation.getAsLong();
            }
        }

        List<Long> executionTimes = new ArrayList<>();

        for (int i = 0; i < MEASURED_RUNS; i++) {

            long startTime = System.nanoTime();

            for (int j = 0; j < OPERATIONS_PER_BATCH; j++) {
                resultSink += operation.getAsLong();
            }

            long endTime = System.nanoTime();

            long averageTime =
                    (endTime - startTime) / OPERATIONS_PER_BATCH;

            executionTimes.add(averageTime);
        }

        Collections.sort(executionTimes);

        long medianTime =
                executionTimes.get(executionTimes.size() / 2);

        double milliseconds =
                medianTime / 1_000_000.0;

        System.out.printf(
                "%-32s %.4f ms%n",
                operationName,
                milliseconds
        );
    }

    private static long countShortages(
            Map<String, Map<String, Integer>> shortages) {

        long count = 0;

        for (Map<String, Integer> products : shortages.values()) {
            count += products.size();
        }

        return count;
    }
}
