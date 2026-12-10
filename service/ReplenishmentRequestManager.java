
package service;

import model.ReplenishmentRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class ReplenishmentRequestManager {

    private final PriorityQueue<ReplenishmentRequest> requests;
    private final Set<String> requestIds;
    private final Map<String, Integer> remainingQuantities;

    public ReplenishmentRequestManager() {

        Comparator<ReplenishmentRequest> comparator =
                Comparator.comparingInt(
                        (ReplenishmentRequest r) ->
                                r.getPriority().getLevel()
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
        remainingQuantities = new HashMap<>();
    }

    public void addRequest(ReplenishmentRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }

        if (!requestIds.add(request.getRequestId())) {
            throw new IllegalArgumentException("Duplicate request ID.");
        }

        requests.add(request);

        remainingQuantities.put(
                request.getRequestId(),
                request.getQuantityRequired()
        );
    }

    public void restoreRequest(
            ReplenishmentRequest request,
            int remainingQuantity) {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }

        if (remainingQuantity <= 0
                || remainingQuantity > request.getQuantityRequired()) {
            throw new IllegalArgumentException(
                    "Invalid remaining quantity."
            );
        }

        if (!requestIds.add(request.getRequestId())) {
            throw new IllegalArgumentException("Duplicate request ID.");
        }

        requests.add(request);
        remainingQuantities.put(
                request.getRequestId(),
                remainingQuantity
        );
    }

    public ReplenishmentRequest getNextRequest() {
        return requests.peek();
    }

    public ReplenishmentRequest processNextRequest() {

        ReplenishmentRequest request = requests.poll();

        if (request != null) {
            requestIds.remove(request.getRequestId());
            remainingQuantities.remove(request.getRequestId());
        }

        return request;
    }

    public boolean cancelRequest(String requestId) {

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException(
                    "Request ID cannot be empty."
            );
        }

        boolean removed = requests.removeIf(
                request -> request.getRequestId().equals(requestId)
        );

        if (removed) {
            requestIds.remove(requestId);
            remainingQuantities.remove(requestId);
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

            String requestId = request.getRequestId();
            String storeId = request.getStoreId();
            String productId = request.getProductId();

            inventoryManager.getInventory(storeId);

            int remaining = remainingQuantities.getOrDefault(
                    requestId,
                    request.getQuantityRequired()
            );

            long available = 0;

            for (String centreId :
                    inventoryManager.getDistributionCentres().keySet()) {

                available += inventoryManager.getStock(
                        centreId,
                        productId
                );
            }

            int allocatedTotal = (int) Math.min(available, remaining);

            if (allocatedTotal == 0) {
                results.put(requestId, 0);
                continue;
            }

            int quantityToAllocate = allocatedTotal;

            for (String centreId :
                    inventoryManager.getDistributionCentres().keySet()) {

                int centreStock = inventoryManager.getStock(
                        centreId,
                        productId
                );

                if (centreStock <= 0) {
                    continue;
                }

                int allocated = Math.min(
                        centreStock,
                        quantityToAllocate
                );

                inventoryManager.removeStock(
                        centreId,
                        productId,
                        allocated
                );

                quantityToAllocate -= allocated;

                if (quantityToAllocate == 0) {
                    break;
                }
            }

            inventoryManager.addStock(
                    storeId,
                    productId,
                    allocatedTotal
            );

            int outstanding = remaining - allocatedTotal;

            results.put(requestId, allocatedTotal);

            if (outstanding == 0) {
                requests.remove(request);
                requestIds.remove(requestId);
                remainingQuantities.remove(requestId);
            } else {
                remainingQuantities.put(requestId, outstanding);
            }
        }

        return results;
    }

    public int getRemainingQuantity(String requestId) {

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException(
                    "Request ID cannot be empty."
            );
        }

        if (!requestIds.contains(requestId)) {
            throw new IllegalArgumentException(
                    "Request not found."
            );
        }

        return remainingQuantities.get(requestId);
    }

    public int getRequestCount() {
        return requests.size();
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }
}
