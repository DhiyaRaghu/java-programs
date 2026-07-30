package kitchen;

import kitchen.model.*;
import kitchen.service.KitchenManager;
import kitchen.service.Pantry;
import kitchen.util.ConsoleLogger;
import kitchen.util.FileHandler;

import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final String BASE_PATH = "C://Users//DHIYA//Downloads//Project kitchen management (2)//Project kitchen management";
    private static final String MENU_FILE = BASE_PATH + "data/menu.txt";
    private static final String INVENTORY_FILE = BASE_PATH + "data/inventory.txt";
    private static final String REPORT_FILE = BASE_PATH + "service_report.txt";

    private static List<Recipe> menu = new ArrayList<>();
    private static Pantry pantry;
    private static KitchenManager kitchenManager;
    private static int orderIdCounter = 100;

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("        WELCOME TO BISTROCONCURRENT          ");
        System.out.println("==============================================");
        System.out.println("Starting up simulation...\n");

        pantry = new Pantry();
        kitchenManager = new KitchenManager(pantry);

        // Load configs
        ConsoleLogger.info("Reading configuration files...");
        menu = FileHandler.loadMenu(MENU_FILE);
        List<Ingredient> initialStock = FileHandler.loadInventory(INVENTORY_FILE);

        if (menu.isEmpty()) {
            ConsoleLogger.error("No dishes loaded. Exiting.");
            return;
        }

        // Add items to pantry
        for (Ingredient ing : initialStock) {
            pantry.addIngredient(ing);
        }
        ConsoleLogger.success("Loaded " + menu.size() + " menu recipes and " + initialStock.size() + " pantry batches.");

        // Clear out expired ingredients immediately
        List<Ingredient> expired = pantry.discardExpiredIngredients();
        if (!expired.isEmpty()) {
            ConsoleLogger.warn("Found and discarded expired items on startup:");
            for (Ingredient ing : expired) {
                System.out.println(" - " + ing.getName() + " (Expired on: " + ing.getExpirationDate() + ")");
            }
        }

        // Spawn chefs
        ConsoleLogger.info("Starting chef threads...");
        kitchenManager.addChef("Gordon", "Grills (Line Cook)");
        kitchenManager.addChef("Julia", "Baking (Sous Chef)");
        kitchenManager.addChef("Remy", "Sauces (Apprentice)");

        try {
            Thread.sleep(500L); // wait for initial chef threads to start up
        } catch (InterruptedException ignored) {}

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("> Option: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    showMenu();
                    break;
                case "2":
                    showPantry();
                    break;
                case "3":
                    placeOrder(scanner);
                    break;
                case "4":
                    showKitchenStatus();
                    break;
                case "5":
                    restockPantry(scanner);
                    break;



                case "7":
                    running = false;
                    break;
                default:
                    ConsoleLogger.error("Invalid choice. Try again.");
                    break;
            }

            try {
                Thread.sleep(300L); // Brief delay for console output formatting
            } catch (InterruptedException ignored) {}
        }

        // Shutdown
        kitchenManager.shutdown(REPORT_FILE);
        System.out.println("Simulation stopped. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n--- BISTRO PANEL ---");
        System.out.println("1. View Menu");
        System.out.println("2. View Pantry Inventory");
        System.out.println("3. Place Customer Order");
        System.out.println("4. View Kitchen Status");
        System.out.println("5. Restock Ingredient");

        System.out.println("7. Exit and Save Report");
        System.out.println("--------------------");
    }

    private static void showMenu() {
        System.out.println("\n=== MENU ===");
        for (int i = 0; i < menu.size(); i++) {
            System.out.println((i + 1) + ". " + menu.get(i).toString());
        }
    }

    private static void showPantry() {
        System.out.println("\n=== PANTRY STOCK ===");
        // Sweep for expired items first (acting as periodic checks)
        List<Ingredient> expired = pantry.discardExpiredIngredients();
        if (!expired.isEmpty()) {
            ConsoleLogger.warn("Cleaned up expired stock:");
            for (Ingredient ing : expired) {
                System.out.println(" - " + ing.getName() + " (Expired on " + ing.getExpirationDate() + ")");
            }
        }

        Map<String, Ingredient> stock = pantry.getStock();
        boolean empty = true;
        for (Ingredient ing : stock.values()) {
            if (!ing.isExpired() && ing.getQuantity() > 0) {
                System.out.println(" - " + ing.getName() + ": " + ing.getQuantity() + " " + ing.getUnit());
                empty = false;
            }
        }
        if (empty) {
            System.out.println("Pantry is empty!");
            return;
        }
    }

    private static void placeOrder(Scanner scanner) {
        showMenu();
        System.out.print("\nEnter recipe numbers to order (comma-separated, e.g. 1,2): ");
        String line = scanner.nextLine().trim();

        if (line.isEmpty()) {
            ConsoleLogger.error("Empty order.");
            return;
        }

        List<Recipe> selected = new ArrayList<>();
        String[] indices = line.split(",");
        for (String idx : indices) {
            try {
                int index = Integer.parseInt(idx.trim()) - 1;
                if (index >= 0 && index < menu.size()) {
                    selected.add(menu.get(index));
                } else {
                    ConsoleLogger.error("Index out of range: " + (index + 1));
                }
            } catch (NumberFormatException e) {
                ConsoleLogger.error("Invalid index token: " + idx);
            }
        }

        if (selected.isEmpty()) {
            ConsoleLogger.error("No valid recipes chosen.");
            return;
        }

        System.out.print("Enter Table Number: ");
        int table = 1;
        try {
            table = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            ConsoleLogger.warn("Invalid table number, defaulting to Table 1.");
        }

        System.out.print("Is VIP Order? (y/n): ");
        boolean isVIP = scanner.nextLine().trim().equalsIgnoreCase("y");

        Order order = new Order(orderIdCounter++, table, selected, isVIP);
        kitchenManager.placeOrder(order);
    }

    private static void showKitchenStatus() {
        System.out.println("\n=== CHEFS STATUS ===");
        for (Chef chef : kitchenManager.getChefs()) {
            Order o = chef.getCurrentOrder();
            if (o != null) {
                System.out.println(" - Chef " + chef.getChefName() + " is cooking Order #" + o.getOrderId() + " (Table " + o.getTableNumber() + ")");
            } else {
                System.out.println(" - Chef " + chef.getChefName() + " is IDLE");
            }
        }

        System.out.println("\n=== ACTIVE QUEUE ===");
        List<Order> active = kitchenManager.getActiveOrders();
        if (active.isEmpty()) {
            System.out.println("No pending orders.");
        } else {
            for (Order o : active) {
                System.out.println(" - " + o.toString());
            }
        }
    }

    private static void restockPantry(Scanner scanner) {
        System.out.println("\n=== RESTOCK ===");
        System.out.print("Ingredient name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            ConsoleLogger.error("Invalid name.");
            return;
        }

        System.out.print("Quantity to add: ");
        double qty = 0;
        try {
            qty = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            ConsoleLogger.error("Invalid quantity.");
            return;
        }

        System.out.print("Unit (e.g. g, ml, units): ");
        String unit = scanner.nextLine().trim();

        System.out.print("Storage Location (FREEZER, FRIDGE, PANTRY): ");
        StorageType type = StorageType.PANTRY;
        try {
            type = StorageType.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            ConsoleLogger.warn("Invalid storage type, using PANTRY.");
        }

        System.out.print("Expiration Date (YYYY-MM-DD) or enter for +7 days: ");
        String expStr = scanner.nextLine().trim();
        LocalDate expDate = LocalDate.now().plusDays(7);
        if (!expStr.isEmpty()) {
            try {
                expDate = LocalDate.parse(expStr);
            } catch (Exception e) {
                ConsoleLogger.warn("Invalid format. Defaulting to +7 days: " + expDate);
            }
        }

        Ingredient ing = new Ingredient(name, qty, unit, expDate, type);
        pantry.addIngredient(ing);
        ConsoleLogger.success("Restocked " + name + " successfully.");
    }


}
