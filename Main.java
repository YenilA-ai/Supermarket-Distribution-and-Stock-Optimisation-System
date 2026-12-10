
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import model.Category;
import model.Product;
import model.Store;
import model.DistributionCentre;
import model.Supplier;
import model.Inventory;
import model.DemandRecord;
import model.ReplenishmentRequest;
import model.RequestPriority;

import service.InventoryManager;
import service.FileStorageManager;
import service.DemandAnalysisManager;
import service.ReplenishmentRequestManager;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final InventoryManager inventoryManager =
            new InventoryManager();

    private static final DemandAnalysisManager demandManager =
            new DemandAnalysisManager();

    private static final ReplenishmentRequestManager replenishmentManager =
            new ReplenishmentRequestManager();

    private static final Map<String, Category> categories =
            new LinkedHashMap<>();

    private static final Map<String, Product> products =
            new LinkedHashMap<>();

    private static List<Product> sortedProducts = new ArrayList<>();

    private static final Map<String, Supplier> suppliers =
            new LinkedHashMap<>();

    private static FileStorageManager storage;

    public static void main(String[] args) {

        try {
            storage = new FileStorageManager();
            loadData();
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Unable to load saved data: " + e.getMessage());
            return;
        }

        boolean running = true;

        System.out.println("====================================");
        System.out.println(" SUPERMARKET STOCK MANAGEMENT SYSTEM");
        System.out.println("====================================");

        while (running) {

            displayMenu();

            int choice = readInteger("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        registerStore();
                        break;
                    case 2:
                        registerDistributionCentre();
                        break;
                    case 3:
                        displayLocations();
                        break;
                    case 4:
                        registerCategory();
                        break;
                    case 5:
                        registerProduct();
                        break;
                    case 6:
                        displayProducts();
                        break;
                    case 7:
                        searchProduct();
                        break;
                    case 8:
                        addStock();
                        break;
                    case 9:
                        removeStock();
                        break;
                    case 10:
                        updateStock();
                        break;
                    case 11:
                        displayStock();
                        break;
                    case 12:
                        searchStockAvailability();
                        break;
                    case 13:
                        findLowStock();
                        break;
                    case 14:
                        registerSupplier();
                        break;
                    case 15:
                        displaySuppliers();
                        break;
                    case 16:
                        recordSale();
                        break;
                    case 17:
                        displayProductDemand();
                        break;
                    case 18:
                        displayStoreDemand();
                        break;
                    case 19:
                        searchDemandBetweenDates();
                        break;
                    case 20:
                        displayTopSellingProducts();
                        break;
                    case 21:
                        registerReplenishmentRequest();
                        break;
                    case 22:
                        displayPendingRequests();
                        break;
                    case 23:
                        processReplenishmentRequests();
                        break;
                    case 24:
                        cancelReplenishmentRequest();
                        break;
                    case 25:
                        displaySeasonalProductDemand();
                        break;
                    case 26:
                        displayUnusuallyHighDemand();
                        break;
                    case 27:
                        displayHighDemandStockShortages();
                        break;
                    case 0:
                        saveData();
                        running = false;
                        System.out.println("Application closed.");
                        break;
                    default:
                        System.out.println("Invalid menu option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void displayMenu() {

        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Register Store");
        System.out.println("2. Register Distribution Centre");
        System.out.println("3. View Registered Locations");
        System.out.println("4. Register Product Category");
        System.out.println("5. Register Product");
        System.out.println("6. View Products");
        System.out.println("7. Search Product");
        System.out.println("8. Add Stock");
        System.out.println("9. Remove Stock");
        System.out.println("10. Update Stock");
        System.out.println("11. View Location Stock");
        System.out.println("12. Search Stock Availability");
        System.out.println("13. Find Low Stock Products");
        System.out.println("14. Register Supplier");
        System.out.println("15. View Suppliers");
        System.out.println("16. Record a Sale");
        System.out.println("17. View Product Demand");
        System.out.println("18. View Store Demand");
        System.out.println("19. Search Demand Between Dates");
        System.out.println("20. View Top-Selling Products");
        System.out.println("21. Register Replenishment Request");
        System.out.println("22. View Pending Replenishment Requests");
        System.out.println("23. Process Replenishment Requests");
        System.out.println("24. Cancel Replenishment Request");
        System.out.println("25. View Seasonal Product Demand");
        System.out.println("26. Detect Unusually High Product Demand");
        System.out.println("27. View High-Demand Stock Shortages");
        System.out.println("0. Exit");
        System.out.println("===============================");
    }

    private static void loadData() throws IOException {

        categories.putAll(storage.loadCategories());

        products.putAll(storage.loadProducts(categories));
        rebuildSortedProducts();

        storage.loadStores(inventoryManager);

        storage.loadDistributionCentres(inventoryManager);

        suppliers.putAll(storage.loadSuppliers());

        storage.loadInventory(inventoryManager);

        storage.loadDemandRecords(demandManager);

        storage.loadReplenishmentRequests(replenishmentManager);

        System.out.println("Saved data loaded successfully.");
    }

    private static void saveData() {

        try {
            storage.saveCategories(categories);
            storage.saveProducts(products);
            storage.saveStores(inventoryManager.getStores());
            storage.saveDistributionCentres(
                    inventoryManager.getDistributionCentres()
            );
            storage.saveSuppliers(suppliers);
            storage.saveInventory(inventoryManager);
            storage.saveDemandRecords(demandManager);
            storage.saveReplenishmentRequests(replenishmentManager);

            System.out.println("Data saved successfully.");

        } catch (IOException e) {
            System.out.println("Unable to save data: " + e.getMessage());
        }
    }

    private static void registerStore() {

        System.out.println("\n--- Register Store ---");

        String id = readText("Store ID: ");
        String name = readText("Store Name: ");
        String location = readText("Store Location: ");

        Store store = new Store(id, name, location);

        inventoryManager.registerStore(store);
        saveData();

        System.out.println("Store registered successfully.");
    }

    private static void registerDistributionCentre() {

        System.out.println("\n--- Register Distribution Centre ---");

        String id = readText("Centre ID: ");
        String name = readText("Centre Name: ");
        String location = readText("Centre Location: ");

        DistributionCentre centre =
                new DistributionCentre(id, name, location);

        inventoryManager.registerDistributionCentre(centre);
        saveData();

        System.out.println("Distribution centre registered successfully.");
    }

    private static void displayLocations() {

        System.out.println("\n--- Registered Stores ---");

        if (inventoryManager.getStores().isEmpty()) {
            System.out.println("No stores registered.");
        } else {
            for (Store store : inventoryManager.getStores().values()) {
                System.out.println(store);
                System.out.println("--------------------");
            }
        }

        System.out.println("\n--- Registered Distribution Centres ---");

        if (inventoryManager.getDistributionCentres().isEmpty()) {
            System.out.println("No distribution centres registered.");
        } else {
            for (DistributionCentre centre :
                    inventoryManager.getDistributionCentres().values()) {
                System.out.println(centre);
                System.out.println("--------------------");
            }
        }
    }

    private static void registerCategory() {

        System.out.println("\n--- Register Product Category ---");

        String id = readText("Category ID: ");

        if (categories.containsKey(id)) {
            throw new IllegalArgumentException("Category ID already exists.");
        }

        String name = readText("Category Name: ");

        Category category = new Category(id, name);
        categories.put(id, category);

        saveData();

        System.out.println("Category registered successfully.");
    }

    private static void registerProduct() {

        System.out.println("\n--- Register Product ---");

        if (categories.isEmpty()) {
            System.out.println("Register a category before adding products.");
            return;
        }

        String id = readText("Product ID: ");

        if (products.containsKey(id)) {
            throw new IllegalArgumentException("Product ID already exists.");
        }

        String name = readText("Product Name: ");

        System.out.println("\nAvailable Categories:");

        for (Category category : categories.values()) {
            System.out.println(
                    category.getCategoryId() + " - "
                            + category.getCategoryName()
            );
        }

        String categoryId = readText("Enter Category ID: ");
        Category category = categories.get(categoryId);

        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }

        double price = readDouble("Unit Price: ");

        Product product = new Product(id, name, category, price);
        products.put(id, product);
        rebuildSortedProducts();

        saveData();

        System.out.println("Product registered successfully.");
    }

    private static void displayProducts() {

        System.out.println("\n--- Registered Products ---");

        if (products.isEmpty()) {
            System.out.println("No products registered.");
            return;
        }

        for (Product product : products.values()) {
            System.out.println(product);
            System.out.println("--------------------");
        }
    }

    private static void searchProduct() {

        System.out.println("\n--- Search Product ---");

        String productId = readText("Enter Product ID: ");
        Product product = binarySearchProduct(productId);

        if (product == null) {
            System.out.println("Product not found.");
        } else {
            System.out.println(product);
        }
    }


    private static void rebuildSortedProducts() {
        sortedProducts = mergeSortProducts(new ArrayList<>(products.values()));
    }

    private static List<Product> mergeSortProducts(List<Product> productList) {

        if (productList.size() <= 1) {
            return productList;
        }

        int middle = productList.size() / 2;

        List<Product> left = new ArrayList<>(
                productList.subList(0, middle)
        );

        List<Product> right = new ArrayList<>(
                productList.subList(middle, productList.size())
        );

        return mergeProducts(
                mergeSortProducts(left),
                mergeSortProducts(right)
        );
    }

    private static List<Product> mergeProducts(
            List<Product> left, List<Product> right) {

        List<Product> merged = new ArrayList<>();
        int leftIndex = 0;
        int rightIndex = 0;

        while (leftIndex < left.size() && rightIndex < right.size()) {

            String leftId = left.get(leftIndex).getProductId();
            String rightId = right.get(rightIndex).getProductId();

            if (leftId.compareToIgnoreCase(rightId) <= 0) {
                merged.add(left.get(leftIndex));
                leftIndex++;
            } else {
                merged.add(right.get(rightIndex));
                rightIndex++;
            }
        }

        while (leftIndex < left.size()) {
            merged.add(left.get(leftIndex));
            leftIndex++;
        }

        while (rightIndex < right.size()) {
            merged.add(right.get(rightIndex));
            rightIndex++;
        }

        return merged;
    }

    private static Product binarySearchProduct(String productId) {

        int low = 0;
        int high = sortedProducts.size() - 1;

        while (low <= high) {

            int middle = low + (high - low) / 2;
            Product current = sortedProducts.get(middle);
            int comparison = current.getProductId().compareToIgnoreCase(productId);

            if (comparison == 0) {
                return current;
            }

            if (comparison < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        return null;
    }

    private static void addStock() {

        System.out.println("\n--- Add Stock ---");

        String locationId = readText("Location ID: ");
        String productId = readText("Product ID: ");

        checkProductExists(productId);

        int quantity = readInteger("Quantity to add: ");

        inventoryManager.addStock(locationId, productId, quantity);
        saveData();

        System.out.println("Stock added successfully.");
    }

    private static void removeStock() {

        System.out.println("\n--- Remove Stock ---");

        String locationId = readText("Location ID: ");
        String productId = readText("Product ID: ");

        checkProductExists(productId);

        int quantity = readInteger("Quantity to remove: ");

        inventoryManager.removeStock(locationId, productId, quantity);
        saveData();

        System.out.println("Stock removed successfully.");
    }

    private static void updateStock() {

        System.out.println("\n--- Update Stock ---");

        String locationId = readText("Location ID: ");
        String productId = readText("Product ID: ");

        checkProductExists(productId);

        int quantity = readInteger("New stock quantity: ");

        inventoryManager.updateStock(locationId, productId, quantity);
        saveData();

        System.out.println("Stock updated successfully.");
    }

    private static void displayStock() {

        System.out.println("\n--- View Location Stock ---");

        String locationId = readText("Location ID: ");

        Inventory inventory = inventoryManager.getInventory(locationId);

        if (inventory.getStockLevels().isEmpty()) {
            System.out.println("No stock recorded at this location.");
            return;
        }

        for (Map.Entry<String, Integer> entry :
                inventory.getStockLevels().entrySet()) {

            Product product = products.get(entry.getKey());

            String productName = product == null
                    ? "Unknown Product"
                    : product.getProductName();

            System.out.println(
                    "Product: " + productName
                            + " | ID: " + entry.getKey()
                            + " | Quantity: " + entry.getValue()
            );
        }
    }

    private static void searchStockAvailability() {

        System.out.println("\n--- Search Stock Availability ---");

        String productId = readText("Enter Product ID: ");

        checkProductExists(productId);

        Map<String, Integer> results =
                inventoryManager.searchProduct(productId);

        if (results.isEmpty()) {
            System.out.println("Product is unavailable at all locations.");
            return;
        }

        System.out.println("Product: "
                + products.get(productId).getProductName());

        for (Map.Entry<String, Integer> entry : results.entrySet()) {
            System.out.println(
                    "Location: " + entry.getKey()
                            + " | Available Stock: " + entry.getValue()
            );
        }
    }

    private static void findLowStock() {

        System.out.println("\n--- Find Low Stock Products ---");

        int threshold = readInteger("Enter stock threshold: ");

        Map<String, Map<String, Integer>> results =
                inventoryManager.findProductsBelowThreshold(threshold);

        if (results.isEmpty()) {
            System.out.println("No products found below this threshold.");
            return;
        }

        for (Map.Entry<String, Map<String, Integer>> location :
                results.entrySet()) {

            System.out.println("\nLocation: " + location.getKey());

            for (Map.Entry<String, Integer> product :
                    location.getValue().entrySet()) {

                Product details = products.get(product.getKey());

                String productName = details == null
                        ? "Unknown Product"
                        : details.getProductName();

                System.out.println(
                        productName + " (" + product.getKey() + ")"
                                + " | Quantity: " + product.getValue()
                );
            }
        }
    }

    private static void registerSupplier() {

        System.out.println("\n--- Register Supplier ---");

        String id = readText("Supplier ID: ");

        if (suppliers.containsKey(id)) {
            throw new IllegalArgumentException("Supplier ID already exists.");
        }

        String name = readText("Supplier Name: ");
        String email = readText("Email: ");
        String phone = readText("Phone Number: ");

        Supplier supplier = new Supplier(id, name, email, phone);

        suppliers.put(id, supplier);
        saveData();

        System.out.println("Supplier registered successfully.");
    }

    private static void displaySuppliers() {

        System.out.println("\n--- Registered Suppliers ---");

        if (suppliers.isEmpty()) {
            System.out.println("No suppliers registered.");
            return;
        }

        for (Supplier supplier : suppliers.values()) {
            System.out.println(supplier);
            System.out.println("--------------------");
        }
    }

    private static void recordSale() {

        System.out.println("\n--- Record a Sale ---");

        if (inventoryManager.getStores().isEmpty()) {
            System.out.println("Register a store before recording sales.");
            return;
        }

        String storeId = readText("Store ID: ");

        if (!inventoryManager.getStores().containsKey(storeId)) {
            throw new IllegalArgumentException("Store not found.");
        }

        String productId = readText("Product ID: ");

        checkProductExists(productId);

        int quantity = readInteger("Quantity sold: ");

        inventoryManager.removeStock(storeId, productId, quantity);

        DemandRecord record = new DemandRecord(
                storeId,
                productId,
                quantity,
                LocalDate.now()
        );

        demandManager.addRecord(record);

        saveData();

        System.out.println("Sale recorded successfully.");
    }

    private static void displayProductDemand() {

        System.out.println("\n--- Product Demand ---");

        Map<String, Integer> demand =
                demandManager.getProductDemand();

        if (demand.isEmpty()) {
            System.out.println("No demand records available.");
            return;
        }

        for (Map.Entry<String, Integer> entry : demand.entrySet()) {

            Product product = products.get(entry.getKey());

            String productName = product == null
                    ? "Unknown Product"
                    : product.getProductName();

            System.out.println(
                    productName + " (" + entry.getKey() + ")"
                            + " | Total Sold: " + entry.getValue()
            );
        }
    }

    private static void displayStoreDemand() {

        System.out.println("\n--- Store Demand ---");

        Map<String, Integer> demand =
                demandManager.getStoreDemand();

        if (demand.isEmpty()) {
            System.out.println("No demand records available.");
            return;
        }

        for (Map.Entry<String, Integer> entry : demand.entrySet()) {

            Store store = inventoryManager.getStores().get(entry.getKey());

            String storeName = store == null
                    ? "Unknown Store"
                    : store.getStoreName();

            System.out.println(
                    storeName + " (" + entry.getKey() + ")"
                            + " | Total Sold: " + entry.getValue()
            );
        }
    }

    private static void searchDemandBetweenDates() {

        System.out.println("\n--- Demand Between Dates ---");

        try {
            LocalDate startDate = LocalDate.parse(
                    readText("Start date (YYYY-MM-DD): ")
            );

            LocalDate endDate = LocalDate.parse(
                    readText("End date (YYYY-MM-DD): ")
            );

            Map<String, Integer> demand =
                    demandManager.getDemandBetweenDates(
                            startDate,
                            endDate
                    );

            if (demand.isEmpty()) {
                System.out.println("No demand records found for this period.");
                return;
            }

            for (Map.Entry<String, Integer> entry : demand.entrySet()) {

                Product product = products.get(entry.getKey());

                String productName = product == null
                        ? "Unknown Product"
                        : product.getProductName();

                System.out.println(
                        productName + " (" + entry.getKey() + ")"
                                + " | Quantity Sold: " + entry.getValue()
                );
            }

        } catch (DateTimeParseException e) {
            System.out.println("Enter dates in YYYY-MM-DD format.");
        }
    }

    private static void displayTopSellingProducts() {

        System.out.println("\n--- Top-Selling Products ---");

        if (demandManager.getRecordCount() == 0) {
            System.out.println("No demand records available.");
            return;
        }

        int rank = 1;

        for (Map.Entry<String, Integer> entry :
                demandManager.getTopSellingProducts()) {

            Product product = products.get(entry.getKey());

            String productName = product == null
                    ? "Unknown Product"
                    : product.getProductName();

            System.out.println(
                    rank + ". " + productName
                            + " (" + entry.getKey() + ")"
                            + " | Total Sold: " + entry.getValue()
            );

            rank++;
        }
    }


    private static void displaySeasonalProductDemand() {

        System.out.println("\n--- Seasonal Product Demand ---");

        Map<String, Map<Integer, Integer>> seasonalDemand =
                demandManager.getSeasonalDemandByProduct();

        if (seasonalDemand.isEmpty()) {
            System.out.println("No demand records available.");
            return;
        }

        for (Product product : products.values()) {

            Map<Integer, Integer> monthlyDemand =
                    seasonalDemand.get(product.getProductId());

            if (monthlyDemand == null || monthlyDemand.isEmpty()) {
                continue;
            }

            System.out.println(
                    "\nProduct: " + product.getProductName()
                            + " (" + product.getProductId() + ")"
            );

            for (Map.Entry<Integer, Integer> entry :
                    new java.util.TreeMap<>(monthlyDemand).entrySet()) {

                String monthName =
                        java.time.Month.of(entry.getKey()).toString();

                System.out.println(
                        monthName + " | Total Sold: " + entry.getValue()
                );
            }
        }
    }

    private static void displayUnusuallyHighDemand() {

        System.out.println("\n--- Unusually High Product Demand ---");

        double multiplier = 2.0;

        Map<String, Map<java.time.YearMonth, Integer>> unusualDemand =
                demandManager.getUnusuallyHighDemand(multiplier);

        if (unusualDemand.isEmpty()) {
            System.out.println("No unusually high demand detected.");
            return;
        }

        System.out.println(
                "Demand threshold: More than " + multiplier
                        + " times the average monthly demand."
        );

        for (Map.Entry<String, Map<java.time.YearMonth, Integer>> productEntry :
                unusualDemand.entrySet()) {

            Product product = products.get(productEntry.getKey());

            String productName = product == null
                    ? "Unknown Product"
                    : product.getProductName();

            System.out.println(
                    "\nProduct: " + productName
                            + " (" + productEntry.getKey() + ")"
            );

            for (Map.Entry<java.time.YearMonth, Integer> monthEntry :
                    new java.util.TreeMap<>(productEntry.getValue()).entrySet()) {

                System.out.println(
                        monthEntry.getKey()
                                + " | Quantity Sold: " + monthEntry.getValue()
                );
            }
        }
    }

    private static void displayHighDemandStockShortages() {

        System.out.println("\n--- High-Demand Stock Shortages ---");

        if (demandManager.getRecordCount() == 0) {
            System.out.println("No demand records available.");
            return;
        }

        int minimumDemand = readInteger("Minimum total demand: ");
        int stockThreshold = readInteger("Stock threshold: ");

        Map<String, Map<String, Integer>> storeProductDemand =
                demandManager.getStoreProductDemand();

        Map<String, Map<String, Integer>> shortages =
                inventoryManager.findHighDemandStockShortages(
                        storeProductDemand,
                        minimumDemand,
                        stockThreshold
                );

        if (shortages.isEmpty()) {
            System.out.println("No high-demand stock shortages found.");
            return;
        }

        for (Map.Entry<String, Map<String, Integer>> storeEntry :
                shortages.entrySet()) {

            Store store = inventoryManager.getStores().get(storeEntry.getKey());
            String storeName = store == null
                    ? "Unknown Store"
                    : store.getStoreName();

            System.out.println("\nStore: " + storeName
                    + " (" + storeEntry.getKey() + ")");

            for (Map.Entry<String, Integer> productEntry :
                    storeEntry.getValue().entrySet()) {

                Product product = products.get(productEntry.getKey());
                String productName = product == null
                        ? "Unknown Product"
                        : product.getProductName();

                int totalDemand = storeProductDemand
                        .get(storeEntry.getKey())
                        .get(productEntry.getKey());

                System.out.println(
                        productName + " (" + productEntry.getKey() + ")"
                                + " | Total Demand: " + totalDemand
                                + " | Current Stock: " + productEntry.getValue()
                );
            }
        }
    }

    private static void registerReplenishmentRequest() {

        System.out.println("\n--- Register Replenishment Request ---");

        String requestId = readText("Request ID: ");
        String storeId = readText("Store ID: ");
        String productId = readText("Product ID: ");

        if (!inventoryManager.getStores().containsKey(storeId)) {
            throw new IllegalArgumentException("Store not found.");
        }

        checkProductExists(productId);

        int quantity = readInteger("Quantity required: ");
        int currentStock = inventoryManager.getStock(storeId, productId);

        System.out.println("Select priority:");
        System.out.println("1. HIGH");
        System.out.println("2. MEDIUM");
        System.out.println("3. LOW");

        RequestPriority priority;

        while (true) {
            int priorityChoice = readInteger("Priority: ");

            if (priorityChoice == 1) {
                priority = RequestPriority.HIGH;
                break;
            } else if (priorityChoice == 2) {
                priority = RequestPriority.MEDIUM;
                break;
            } else if (priorityChoice == 3) {
                priority = RequestPriority.LOW;
                break;
            }

            System.out.println("Choose 1, 2 or 3.");
        }

        double expectedDemand = readDouble("Expected demand: ");

        LocalDateTime requestDateTime = LocalDateTime.now();
        LocalDateTime deliveryDeadline;

        while (true) {
            String deadline = readText(
                    "Delivery deadline (YYYY-MM-DDTHH:MM): "
            );

            try {
                deliveryDeadline = LocalDateTime.parse(deadline);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DDTHH:MM.");
            }
        }

        ReplenishmentRequest request = new ReplenishmentRequest(
                requestId,
                storeId,
                productId,
                quantity,
                currentStock,
                priority,
                requestDateTime,
                expectedDemand,
                deliveryDeadline
        );

        replenishmentManager.addRequest(request);
        saveData();

        System.out.println("Replenishment request registered successfully.");
    }

    private static void displayPendingRequests() {

        System.out.println("\n--- Pending Replenishment Requests ---");

        if (replenishmentManager.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }

        for (ReplenishmentRequest request :
                replenishmentManager.getPendingRequests()) {

            System.out.println(request);
            System.out.println(
                    "Remaining Quantity: "
                            + replenishmentManager.getRemainingQuantity(
                                    request.getRequestId()
                            )
            );
            System.out.println("--------------------");
        }
    }

    private static void processReplenishmentRequests() {

        System.out.println("\n--- Process Replenishment Requests ---");

        if (replenishmentManager.isEmpty()) {
            System.out.println("No pending requests to process.");
            return;
        }

        Map<String, Integer> results =
                replenishmentManager.processPendingRequests(
                        inventoryManager
                );

        for (Map.Entry<String, Integer> entry : results.entrySet()) {

            System.out.println(
                    "Request " + entry.getKey()
                            + " | Allocated: " + entry.getValue()
            );

            try {
                System.out.println(
                        "Still Required: "
                                + replenishmentManager.getRemainingQuantity(
                                        entry.getKey()
                                )
                );
            } catch (IllegalArgumentException e) {
                System.out.println("Request completed.");
            }
        }

        saveData();
    }

    private static void cancelReplenishmentRequest() {

        System.out.println("\n--- Cancel Replenishment Request ---");

        String requestId = readText("Request ID: ");

        if (replenishmentManager.cancelRequest(requestId)) {
            saveData();
            System.out.println("Replenishment request cancelled.");
        } else {
            System.out.println("Pending request not found.");
        }
    }

    private static void checkProductExists(String productId) {

        if (!products.containsKey(productId)) {
            throw new IllegalArgumentException("Product not found.");
        }
    }

    private static String readText(String prompt) {

        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInteger(String prompt) {

        while (true) {
            System.out.print(prompt);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {

        while (true) {
            System.out.print(prompt);

            try {
                double value =
                        Double.parseDouble(scanner.nextLine().trim());

                if (!Double.isFinite(value) || value < 0) {
                    System.out.println("Enter a valid non-negative price.");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid price.");
            }
        }
    }
}
