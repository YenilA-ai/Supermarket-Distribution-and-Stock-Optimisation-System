
import java.util.Scanner;

import model.Store;
import model.DistributionCentre;
import service.InventoryManager;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final InventoryManager inventoryManager =
            new InventoryManager();

    public static void main(String[] args) {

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

                    case 0:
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
        System.out.println("0. Exit");
        System.out.println("===============================");
    }

    private static void registerStore() {

        System.out.println("\n--- Register Store ---");

        String id = readText("Store ID: ");
        String name = readText("Store Name: ");
        String location = readText("Store Location: ");

        Store store = new Store(id, name, location);

        inventoryManager.registerStore(store);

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
}
