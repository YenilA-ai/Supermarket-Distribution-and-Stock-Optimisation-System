
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import model.Category;
import model.Product;
import model.Store;
import model.DistributionCentre;
import model.Supplier;
import model.Inventory;
import service.InventoryManager;
import service.FileStorageManager;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final InventoryManager inventoryManager =
            new InventoryManager();

    private static final Map<String, Category> categories =
            new LinkedHashMap<>();

    private static final Map<String, Product> products =
            new LinkedHashMap<>();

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
        System.out.println("0. Exit");
        System.out.println("===============================");
    }

    private static void loadData() throws IOException {

        categories.putAll(storage.loadCategories());

        products.putAll(storage.loadProducts(categories));

        storage.loadStores(inventoryManager);

        storage.loadDistributionCentres(inventoryManager);

        suppliers.putAll(storage.loadSuppliers());

        storage.loadInventory(inventoryManager);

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
        Product product = products.get(productId);

        if (product == null) {
            System.out.println("Product not found.");
        } else {
            System.out.println(product);
        }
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
