
package service;

import model.DemandRecord;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DemandAnalysisManager {

    private final List<DemandRecord> records;

    public DemandAnalysisManager() {
        records = new ArrayList<>();
    }

    public void addRecord(DemandRecord record) {

        if (record == null) {
            throw new IllegalArgumentException("Demand record cannot be null.");
        }

        records.add(record);
    }

    public List<DemandRecord> getRecords() {
        return new ArrayList<>(records);
    }

    public Map<String, Integer> getProductDemand() {

        Map<String, Integer> demand = new HashMap<>();

        for (DemandRecord record : records) {
            demand.merge(
                    record.getProductId(),
                    record.getQuantitySold(),
                    Integer::sum
            );
        }

        return demand;
    }

    public Map<String, Integer> getStoreDemand() {

        Map<String, Integer> demand = new HashMap<>();

        for (DemandRecord record : records) {
            demand.merge(
                    record.getStoreId(),
                    record.getQuantitySold(),
                    Integer::sum
            );
        }

        return demand;
    }

    public Map<String, Map<String, Integer>> getStoreProductDemand() {

        Map<String, Map<String, Integer>> demand = new HashMap<>();

        for (DemandRecord record : records) {

            demand
                    .computeIfAbsent(
                            record.getStoreId(),
                            key -> new HashMap<>()
                    )
                    .merge(
                            record.getProductId(),
                            record.getQuantitySold(),
                            Integer::sum
                    );
        }

        return demand;
    }

    public Map<String, Integer> getDemandBetweenDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid date range.");
        }

        Map<String, Integer> demand = new HashMap<>();

        for (DemandRecord record : records) {

            LocalDate date = record.getSaleDate();

            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                demand.merge(
                        record.getProductId(),
                        record.getQuantitySold(),
                        Integer::sum
                );
            }
        }

        return demand;
    }

    public List<Map.Entry<String, Integer>> getTopSellingProducts() {

        List<Map.Entry<String, Integer>> ranking =
                new ArrayList<>(getProductDemand().entrySet());

        ranking.sort(
                Map.Entry.<String, Integer>comparingByValue().reversed()
        );

        return ranking;
    }

    public List<Map.Entry<String, Integer>> getLowDemandProducts(
            int maximumDemand) {

        if (maximumDemand < 0) {
            throw new IllegalArgumentException(
                    "Maximum demand cannot be negative."
            );
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        for (Map.Entry<String, Integer> entry :
                getProductDemand().entrySet()) {

            if (entry.getValue() <= maximumDemand) {
                result.add(entry);
            }
        }

        result.sort(Map.Entry.comparingByValue());

        return result;
    }

    public List<Map.Entry<String, Integer>> getHighDemandStores(
            int minimumDemand) {

        if (minimumDemand < 0) {
            throw new IllegalArgumentException(
                    "Minimum demand cannot be negative."
            );
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        for (Map.Entry<String, Integer> entry :
                getStoreDemand().entrySet()) {

            if (entry.getValue() >= minimumDemand) {
                result.add(entry);
            }
        }

        result.sort(
                Map.Entry.<String, Integer>comparingByValue().reversed()
        );

        return result;
    }

    public Map<String, Map<Integer, Integer>> getSeasonalDemandByProduct() {

        Map<String, Map<Integer, Integer>> seasonalDemand =
                new HashMap<>();

        for (DemandRecord record : records) {

            String productId = record.getProductId();
            int month = record.getSaleDate().getMonthValue();

            seasonalDemand
                    .computeIfAbsent(productId, key -> new HashMap<>())
                    .merge(
                            month,
                            record.getQuantitySold(),
                            Integer::sum
                    );
        }

        return seasonalDemand;
    }

    public Map<String, Map<YearMonth, Integer>>
            getUnusuallyHighDemand(double multiplier) {

        if (!Double.isFinite(multiplier) || multiplier <= 1.0) {
            throw new IllegalArgumentException(
                    "Multiplier must be greater than 1."
            );
        }

        Map<String, Map<YearMonth, Integer>> monthlyDemand =
                new HashMap<>();

        for (DemandRecord record : records) {

            String productId = record.getProductId();
            YearMonth month = YearMonth.from(record.getSaleDate());

            monthlyDemand
                    .computeIfAbsent(productId, key -> new HashMap<>())
                    .merge(
                            month,
                            record.getQuantitySold(),
                            Integer::sum
                    );
        }

        Map<String, Map<YearMonth, Integer>> unusualDemand =
                new HashMap<>();

        for (Map.Entry<String, Map<YearMonth, Integer>> product :
                monthlyDemand.entrySet()) {

            Map<YearMonth, Integer> months = product.getValue();

            if (months.size() < 3) {
                continue;
            }

            double totalDemand = 0;

            for (int quantity : months.values()) {
                totalDemand += quantity;
            }

            double averageDemand = totalDemand / months.size();
            double threshold = averageDemand * multiplier;

            Map<YearMonth, Integer> unusualMonths = new HashMap<>();

            for (Map.Entry<YearMonth, Integer> month :
                    months.entrySet()) {

                if (month.getValue() > threshold) {
                    unusualMonths.put(
                            month.getKey(),
                            month.getValue()
                    );
                }
            }

            if (!unusualMonths.isEmpty()) {
                unusualDemand.put(product.getKey(), unusualMonths);
            }
        }

        return unusualDemand;
    }

    public int getRecordCount() {
        return records.size();
    }
}
