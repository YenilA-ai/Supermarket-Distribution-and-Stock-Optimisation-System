
import model.ReplenishmentRequest;
import model.RequestPriority;
import service.ReplenishmentRequestManager;
import java.time.LocalDateTime;
import java.util.List;

public class ReplenishmentRequestManagerTest {

    public static void main(String[] args) {

        ReplenishmentRequestManager manager =
                new ReplenishmentRequestManager();

        LocalDateTime now = LocalDateTime.of(2026, 12, 9, 10, 0);

        ReplenishmentRequest low = createRequest(
                "R001", RequestPriority.LOW, 50, 100, 20, now);

        ReplenishmentRequest medium = createRequest(
                "R002", RequestPriority.MEDIUM, 30, 100, 40, now);

        ReplenishmentRequest highNormal = createRequest(
                "R003", RequestPriority.HIGH, 40, 100, 60, now);

        ReplenishmentRequest highShortage = createRequest(
                "R004", RequestPriority.HIGH, 5, 100, 80, now);

        manager.addRequest(low);
        manager.addRequest(medium);
        manager.addRequest(highNormal);
        manager.addRequest(highShortage);

        check(manager.getRequestCount() == 4,
                "Register replenishment requests");

        check(manager.getNextRequest().getRequestId().equals("R004"),
                "Prioritise high priority requests");

        List<ReplenishmentRequest> pending =
                manager.getPendingRequests();

        check(pending.size() == 4,
                "Retrieve pending requests");

        check(pending.get(0).getRequestId().equals("R004"),
                "Prioritise greatest stock shortage");

        check(pending.get(1).getRequestId().equals("R003"),
                "Order remaining high priority requests");

        check(pending.get(2).getRequestId().equals("R002"),
                "Process medium priority after high priority");

        check(pending.get(3).getRequestId().equals("R001"),
                "Process low priority last");

        boolean duplicateHandled = false;

        try {
            manager.addRequest(createRequest(
                    "R001", RequestPriority.HIGH,
                    10, 100, 50, now));
        } catch (IllegalArgumentException e) {
            duplicateHandled = true;
        }

        check(duplicateHandled,
                "Prevent duplicate request IDs");

        check(manager.cancelRequest("R002"),
                "Cancel pending request");

        check(manager.getRequestCount() == 3,
                "Update request count after cancellation");

        ReplenishmentRequest processed =
                manager.processNextRequest();

        check(processed.getRequestId().equals("R004"),
                "Process highest priority request first");

        check(manager.getRequestCount() == 2,
                "Update request count after processing");

        manager.processNextRequest();
        manager.processNextRequest();

        check(manager.isEmpty(),
                "Check empty request queue");

        System.out.println("All replenishment manager tests passed!");
    }

    private static ReplenishmentRequest createRequest(
            String requestId,
            RequestPriority priority,
            int currentStock,
            int quantity,
            double demand,
            LocalDateTime now) {

        return new ReplenishmentRequest(
                requestId,
                "S001",
                "P001",
                quantity,
                currentStock,
                priority,
                now,
                demand,
                now.plusDays(2)
        );
    }

    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new IllegalStateException(
                    "Test failed: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}
