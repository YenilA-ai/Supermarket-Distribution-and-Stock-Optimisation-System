
package service;

import model.Category;
import model.Product;
import model.Store;
import model.DistributionCentre;
import model.Supplier;
import model.Inventory;
import model.DemandRecord;
import model.ReplenishmentRequest;
import model.RequestPriority;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FileStorageManager {

    private final Path dataDirectory = Path.of("Data");

    public FileStorageManager() throws IOException {
        Files.createDirectories(dataDirectory);
    }

    public void saveCategories(Map<String, Category> categories)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Category category : categories.values()) {
            lines.add(encode(category.getCategoryId()) + "|"
                    + encode(category.getCategoryName()));
        }

        writeFile("categories.txt", lines);
    }

    public Map<String, Category> loadCategories() throws IOException {

        Map<String, Category> categories = new LinkedHashMap<>();

        for (String line : readFile("categories.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 2) {
                continue;
            }

            String id = decode(fields[0]);
            String name = decode(fields[1]);

            categories.put(id, new Category(id, name));
        }

        return categories;
    }

    public void saveProducts(Map<String, Product> products)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Product product : products.values()) {
            lines.add(encode(product.getProductId()) + "|"
                    + encode(product.getProductName()) + "|"
                    + encode(product.getCategory().getCategoryId()) + "|"
                    + product.getUnitPrice());
        }

        writeFile("products.txt", lines);
    }

    public Map<String, Product> loadProducts(
            Map<String, Category> categories) throws IOException {

        Map<String, Product> products = new LinkedHashMap<>();

        for (String line : readFile("products.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 4) {
                continue;
            }

            String id = decode(fields[0]);
            String name = decode(fields[1]);
            String categoryId = decode(fields[2]);

            Category category = categories.get(categoryId);

            if (category == null) {
                continue;
            }

            double price = Double.parseDouble(fields[3]);

            products.put(
                    id,
                    new Product(id, name, category, price)
            );
        }

        return products;
    }

    public void saveStores(Map<String, Store> stores)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Store store : stores.values()) {
            lines.add(encode(store.getStoreId()) + "|"
                    + encode(store.getStoreName()) + "|"
                    + encode(store.getLocation()));
        }

        writeFile("stores.txt", lines);
    }

    public void loadStores(InventoryManager manager)
            throws IOException {

        for (String line : readFile("stores.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 3) {
                continue;
            }

            manager.registerStore(
                    new Store(
                            decode(fields[0]),
                            decode(fields[1]),
                            decode(fields[2])
                    )
            );
        }
    }

    public void saveDistributionCentres(
            Map<String, DistributionCentre> centres) throws IOException {

        List<String> lines = new ArrayList<>();

        for (DistributionCentre centre : centres.values()) {
            lines.add(encode(centre.getCentreId()) + "|"
                    + encode(centre.getCentreName()) + "|"
                    + encode(centre.getLocation()));
        }

        writeFile("distribution_centres.txt", lines);
    }

    public void loadDistributionCentres(InventoryManager manager)
            throws IOException {

        for (String line : readFile("distribution_centres.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 3) {
                continue;
            }

            manager.registerDistributionCentre(
                    new DistributionCentre(
                            decode(fields[0]),
                            decode(fields[1]),
                            decode(fields[2])
                    )
            );
        }
    }

    public void saveSuppliers(Map<String, Supplier> suppliers)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Supplier supplier : suppliers.values()) {
            lines.add(encode(supplier.getSupplierId()) + "|"
                    + encode(supplier.getSupplierName()) + "|"
                    + encode(supplier.getEmail()) + "|"
                    + encode(supplier.getPhoneNumber()));
        }

        writeFile("suppliers.txt", lines);
    }

    public Map<String, Supplier> loadSuppliers() throws IOException {

        Map<String, Supplier> suppliers = new LinkedHashMap<>();

        for (String line : readFile("suppliers.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 4) {
                continue;
            }

            String id = decode(fields[0]);

            suppliers.put(
                    id,
                    new Supplier(
                            id,
                            decode(fields[1]),
                            decode(fields[2]),
                            decode(fields[3])
                    )
            );
        }

        return suppliers;
    }

    public void saveDemandRecords(DemandAnalysisManager manager)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (DemandRecord record : manager.getRecords()) {
            lines.add(
                    encode(record.getStoreId()) + "|"
                            + encode(record.getProductId()) + "|"
                            + record.getQuantitySold() + "|"
                            + record.getSaleDate()
            );
        }

        writeFile("demand_records.txt", lines);
    }

    public void loadDemandRecords(DemandAnalysisManager manager)
            throws IOException {

        for (String line : readFile("demand_records.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 4) {
                continue;
            }

            manager.addRecord(
                    new DemandRecord(
                            decode(fields[0]),
                            decode(fields[1]),
                            Integer.parseInt(fields[2]),
                            LocalDate.parse(fields[3])
                    )
            );
        }
    }

    public void saveReplenishmentRequests(
            ReplenishmentRequestManager manager) throws IOException {

        List<String> lines = new ArrayList<>();

        for (ReplenishmentRequest request :
                manager.getPendingRequests()) {

            lines.add(
                    encode(request.getRequestId()) + "|"
                            + encode(request.getStoreId()) + "|"
                            + encode(request.getProductId()) + "|"
                            + request.getQuantityRequired() + "|"
                            + request.getCurrentStockLevel() + "|"
                            + request.getPriority().name() + "|"
                            + request.getRequestDateTime() + "|"
                            + request.getExpectedDemand() + "|"
                            + request.getDeliveryDeadline() + "|"
                            + manager.getRemainingQuantity(
                                    request.getRequestId()
                            )
            );
        }

        writeFile("replenishment_requests.txt", lines);
    }

    public void loadReplenishmentRequests(
            ReplenishmentRequestManager manager) throws IOException {

        for (String line : readFile("replenishment_requests.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 10) {
                continue;
            }

            String requestId = decode(fields[0]);
            String storeId = decode(fields[1]);
            String productId = decode(fields[2]);

            int quantityRequired = Integer.parseInt(fields[3]);
            int currentStockLevel = Integer.parseInt(fields[4]);

            RequestPriority priority =
                    RequestPriority.valueOf(fields[5]);

            LocalDateTime requestDateTime =
                    LocalDateTime.parse(fields[6]);

            double expectedDemand =
                    Double.parseDouble(fields[7]);

            LocalDateTime deliveryDeadline =
                    LocalDateTime.parse(fields[8]);

            int remainingQuantity =
                    Integer.parseInt(fields[9]);

            ReplenishmentRequest request =
                    new ReplenishmentRequest(
                            requestId,
                            storeId,
                            productId,
                            quantityRequired,
                            currentStockLevel,
                            priority,
                            requestDateTime,
                            expectedDemand,
                            deliveryDeadline
                    );

            manager.restoreRequest(request, remainingQuantity);
        }
    }

    public void saveInventory(InventoryManager manager)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Map.Entry<String, Inventory> location :
                manager.getInventories().entrySet()) {

            for (Map.Entry<String, Integer> stock :
                    location.getValue().getStockLevels().entrySet()) {

                lines.add(
                        encode(location.getKey()) + "|"
                                + encode(stock.getKey()) + "|"
                                + stock.getValue()
                );
            }
        }

        writeFile("inventory.txt", lines);
    }

    public void loadInventory(InventoryManager manager)
            throws IOException {

        for (String line : readFile("inventory.txt")) {

            String[] fields = line.split("\\|", -1);

            if (fields.length != 3) {
                continue;
            }

            String locationId = decode(fields[0]);
            String productId = decode(fields[1]);
            int quantity = Integer.parseInt(fields[2]);

            if (manager.getInventories().containsKey(locationId)
                    && quantity > 0) {

                manager.addStock(locationId, productId, quantity);
            }
        }
    }

    private void writeFile(String fileName, List<String> lines)
            throws IOException {

        Files.write(
                dataDirectory.resolve(fileName),
                lines,
                StandardCharsets.UTF_8
        );
    }

    private List<String> readFile(String fileName)
            throws IOException {

        Path file = dataDirectory.resolve(fileName);

        if (!Files.exists(file)) {
            return new ArrayList<>();
        }

        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    private String encode(String value) {

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {

        return new String(
                Base64.getUrlDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }
}
