
package service;

import model.ReplenishmentRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class ReplenishmentRequestManager {

    private final PriorityQueue<ReplenishmentRequest> requests;
    private final Set<String> requestIds;

    public ReplenishmentRequestManager() {

        Comparator<ReplenishmentRequest> comparator =
                Comparator.comparingInt(
                        (ReplenishmentRequest r) -> r.getPriority().getLevel()
                ).reversed()
                .thenComparingDouble(
                        r -> (double) r.getCurrentStockLevel()
                                / r.getQuantityRequired()
                )
                .thenComparing(
                        Comparator.comparingDouble(
                                ReplenishmentRequest::getExpectedDemand
                        ).reversed()
                )
                .thenComparing(
                        ReplenishmentRequest::getDeliveryDeadline
                )
                .thenComparing(
                        ReplenishmentRequest::getRequestDateTime
                );

        requests = new PriorityQueue<>(comparator);
        requestIds = new HashSet<>();
    }

    public void addRequest(ReplenishmentRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }

        if (!requestIds.add(request.getRequestId())) {
            throw new IllegalArgumentException("Duplicate request ID.");
        }

        requests.add(request);
    }

    public ReplenishmentRequest getNextRequest() {
        return requests.peek();
    }

    public ReplenishmentRequest processNextRequest() {

        ReplenishmentRequest request = requests.poll();

        if (request != null) {
            requestIds.remove(request.getRequestId());
        }

        return request;
    }

    public boolean cancelRequest(String requestId) {

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("Request ID cannot be empty.");
        }

        boolean removed = requests.removeIf(
                request -> request.getRequestId().equals(requestId)
        );

        if (removed) {
            requestIds.remove(requestId);
        }

        return removed;
    }

    public List<ReplenishmentRequest> getPendingRequests() {

        PriorityQueue<ReplenishmentRequest> sortedRequests =
                new PriorityQueue<>(requests);

        List<ReplenishmentRequest> result = new ArrayList<>();

        while (!sortedRequests.isEmpty()) {
            result.add(sortedRequests.poll());
        }

        return result;
    }

    public Map<String, Integer> processPendingRequests(
            InventoryManager inventoryManager) {

        if (inventoryManager == null) {
            throw new IllegalArgumentException(
                    "Inventory manager cannot be null."
            );
        }

        Map<String, Integer> results = new LinkedHashMap<>();

        List<ReplenishmentRequest> pendingRequests =
                getPendingRequests();

        for (ReplenishmentRequest request : pendingRequests) {

            inventoryManager.getInventory(request.getStoreId());

            int required = request.getQuantityRequired();
            int available = 0;

            for (String centreId :
                    inventoryManager.getDistributionCentres().keySet()) {

                available += inventoryManager.getStock(
                        centreId,
                        request.getProductId()
                );
            }

            if (available < required) {
                results.put(request.getRequestId(), 0);
                continue;
            }

            int remaining = required;

            for (String centreId :
                    inventoryManager.getDistributionCentres().keySet()) {

                int centreStock = inventoryManager.getStock(
                        centreId,
                        request.getProductId()
                );

                if (centreStock == 0) {
                    continue;
                }

                int allocated = Math.min(centreStock, remaining);

                inventoryManager.removeStock(
                        centreId,
                        request.getProductId(),
                        allocated
                );

                remaining -= allocated;

                if (remaining == 0) {
                    break;
                }
            }

            inventoryManager.addStock(
                    request.getStoreId(),
                    request.getProductId(),
                    required
            );

            results.put(request.getRequestId(), required);

            requests.remove(request);
            requestIds.remove(request.getRequestId());
        }

        return results;
    }

    public int getRequestCount() {
        return requests.size();
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }
}
