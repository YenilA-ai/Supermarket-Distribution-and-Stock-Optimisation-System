
package service;

import model.DemandRecord;

import java.time.LocalDate;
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

        result.sort(
                Map.Entry.comparingByValue()
        );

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

    public int getRecordCount() {
        return records.size();
    }
}
