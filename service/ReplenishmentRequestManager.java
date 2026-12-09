
package service;

import model.ReplenishmentRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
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
                        ReplenishmentRequest::getExpectedDemand,
                        Comparator.reverseOrder()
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

    public int getRequestCount() {
        return requests.size();
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }
}
