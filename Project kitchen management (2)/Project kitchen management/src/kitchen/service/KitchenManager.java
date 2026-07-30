package kitchen.service;

import kitchen.model.Chef;
import kitchen.model.GrillChef;
import kitchen.model.PastryChef;
import kitchen.model.Order;
import kitchen.model.Recipe;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class KitchenManager {
    private Pantry pantry;
    private List<Order> orderQueue = new ArrayList<>();
    private List<Chef> chefs = new ArrayList<>();
    private List<Order> allOrdersHistory = new ArrayList<>();

    // Statistics
    private int totalOrdersCount = 0;
    private int successfulOrdersCount = 0;
    private int failedOrdersCount = 0;
    private Map<String, Integer> preparedDishesCount = new HashMap<>();

    public KitchenManager(Pantry pantry) {
        this.pantry = pantry;
    }

    public Pantry getPantry() {
        return pantry;
    }

    public synchronized void addChef(String name, String specialty) {
        Chef chef;
        String spec = specialty.toLowerCase();
        if (spec.contains("grill")) {
            chef = new GrillChef(name, this);
        } else if (spec.contains("pastry") || spec.contains("bake")) {
            chef = new PastryChef(name, this);
        } else {
            // Default to GrillChef if unknown specialty
            chef = new GrillChef(name, this);
        }
        chefs.add(chef);
        chef.start();
    }

    public List<Chef> getChefs() {
        return chefs;
    }

    /**
     * Adds an order to the queue. If it is a VIP order, inserts it at the front of the queue
     * (after existing VIP orders) to prioritize it.
     */
    public synchronized void placeOrder(Order order) {
        totalOrdersCount++;
        allOrdersHistory.add(order);

        if (order.isVIP()) {
            System.out.println("[VIP ORDER] Table " + order.getTableNumber() + " placed a VIP Order #" + order.getOrderId() + "!");
            // Find insertion point to maintain FIFO order among VIPs
            int index = 0;
            while (index < orderQueue.size() && orderQueue.get(index).isVIP()) {
                index++;
            }
            orderQueue.add(index, order);
        } else {
            System.out.println("[INFO] Table " + order.getTableNumber() + " placed Order #" + order.getOrderId() + ".");
            orderQueue.add(order);
        }
    }

    /**
     * Retrieves and removes the next order from the queue. Returns null if empty.
     */
    public synchronized Order getNextOrder() {
        if (orderQueue.isEmpty()) {
            return null;
        }
        return orderQueue.remove(0); // Take from the front of the queue
    }

    public synchronized void recordSuccess(Order order) {
        successfulOrdersCount++;
        for (Recipe recipe : order.getRecipes()) {
            preparedDishesCount.put(recipe.getName(), preparedDishesCount.getOrDefault(recipe.getName(), 0) + 1);
        }
        System.out.println("[SUCCESS] Order #" + order.getOrderId() + " served successfully.");
    }

    public synchronized void recordFailure(Order order, String reason) {
        failedOrdersCount++;
        System.out.println("[ERROR] Order #" + order.getOrderId() + " failed: " + reason);
    }

    public synchronized List<Order> getActiveOrders() {
        List<Order> active = new ArrayList<>();
        for (Order o : allOrdersHistory) {
            if (o.getStatus() == kitchen.model.OrderStatus.PENDING || o.getStatus() == kitchen.model.OrderStatus.PREPARING) {
                active.add(o);
            }
        }
        return active;
    }

    public synchronized List<Order> getAllOrdersHistory() {
        return new ArrayList<>(allOrdersHistory);
    }

    public void shutdown(String reportPath) {
        System.out.println("\nStopping kitchen service... Shutting down chef threads.");
        
        for (Chef chef : chefs) {
            chef.shutdown();
        }

        // Wait for chef threads to exit
        for (Chef chef : chefs) {
            try {
                chef.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Write the report file
        writeServiceReport(reportPath);
    }

    private void writeServiceReport(String path) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            bw.write("====================================================\n");
            bw.write("         BISTRO CONCURRENT - SERVICE REPORT         \n");
            bw.write("====================================================\n");
            bw.write("Generated At: " + LocalDateTime.now().format(formatter) + "\n\n");

            bw.write("--- STATISTICS ---\n");
            bw.write("Total Orders:       " + totalOrdersCount + "\n");
            bw.write("Successful Orders:  " + successfulOrdersCount + "\n");
            bw.write("Failed Orders:      " + failedOrdersCount + "\n");
            double successRate = totalOrdersCount == 0 ? 0.0 : ((double) successfulOrdersCount / totalOrdersCount) * 100;
            bw.write("Success Rate:       " + String.format("%.2f", successRate) + "%\n\n");

            bw.write("--- DISHES SERVED ---\n");
            if (preparedDishesCount.isEmpty()) {
                bw.write("None\n");
            } else {
                for (Map.Entry<String, Integer> entry : preparedDishesCount.entrySet()) {
                    bw.write("- " + entry.getKey() + ": " + entry.getValue() + "\n");
                }
            }
            bw.write("\n");

            bw.write("--- WASTED INGREDIENTS ---\n");
            Map<String, Double> wasted = pantry.getWastedIngredients();
            if (wasted.isEmpty()) {
                bw.write("None\n");
            } else {
                for (Map.Entry<String, Double> entry : wasted.entrySet()) {
                    bw.write("- " + entry.getKey() + ": " + entry.getValue() + "\n");
                }
            }
            bw.write("\n");

            bw.write("--- REMAINING PANTRY STOCK ---\n");
            Map<String, Double> stockSummary = pantry.getInventorySummary();
            for (Map.Entry<String, Double> entry : stockSummary.entrySet()) {
                bw.write("- " + entry.getKey() + ": " + entry.getValue() + "\n");
            }

            bw.write("\n====================================================\n");
            System.out.println("[SUCCESS] Service report saved to: " + path);
        } catch (IOException e) {
            System.out.println("[ERROR] Failed to save report: " + e.getMessage());
        }
    }
}
