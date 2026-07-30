package kitchen.model;

import kitchen.service.KitchenManager;

// Abstract Base Class - demonstrates Abstraction and Inheritance (extends Thread)
public abstract class Chef extends Thread {
    // Encapsulation - private fields accessible only through public getters/setters
    private String chefName;
    private String specialty;
    private KitchenManager kitchenManager;
    private boolean running = true;
    private Order currentOrder = null;

    public Chef(String chefName, String specialty, KitchenManager kitchenManager) {
        this.chefName = chefName;
        this.specialty = specialty;
        this.kitchenManager = kitchenManager;
    }

    public String getChefName() {
        return chefName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void shutdown() {
        this.running = false;
        this.interrupt(); // Interrupt sleep state to shut down immediately
    }

    public Order getCurrentOrder() {
        return currentOrder;
    }

    // Abstract Method - must be implemented by concrete subclasses (Abstraction)
    protected abstract void cook(Recipe recipe) throws InterruptedException;

    @Override
    public void run() {
        System.out.println("[" + chefName + " - " + specialty + "] entered the kitchen and is ready.");
        
        while (running) {
            try {
                // Poll kitchen manager for a pending order
                currentOrder = kitchenManager.getNextOrder();
                
                if (currentOrder != null) {
                    currentOrder.setStatus(OrderStatus.PREPARING);
                    System.out.println("[" + chefName + "] is starting Order #" + currentOrder.getOrderId() + " for Table " + currentOrder.getTableNumber());
                    
                    // Deduct ingredients atomically
                    boolean hasIngredients = kitchenManager.getPantry().consumeIngredientsForOrder(currentOrder);
                    
                    if (hasIngredients) {
                        for (Recipe recipe : currentOrder.getRecipes()) {
                            // Dynamic Method Dispatch (Polymorphism) - calls subclass implementation of cook
                            cook(recipe);
                        }
                        currentOrder.setStatus(OrderStatus.READY);
                        System.out.println("[" + chefName + "] completed Order #" + currentOrder.getOrderId());
                        kitchenManager.recordSuccess(currentOrder);
                    } else {
                        currentOrder.setStatus(OrderStatus.FAILED);
                        System.out.println("[WARNING] [" + chefName + "] aborted Order #" + currentOrder.getOrderId() + " - Out of ingredients.");
                        kitchenManager.recordFailure(currentOrder, "Out of ingredients");
                    }
                    currentOrder = null;
                } else {
                    // Poll wait period
                    Thread.sleep(1000L);
                }
            } catch (InterruptedException e) {
                break; // Exit thread loop on shutdown
            }
        }
        System.out.println("[" + chefName + "] is leaving the kitchen.");
    }
}
