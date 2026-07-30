package kitchen.model;

import kitchen.service.KitchenManager;

// Concrete Subclass - demonstrates Inheritance (extends Chef)
public class PastryChef extends Chef {

    public PastryChef(String chefName, KitchenManager kitchenManager) {
        // Calls the constructor of the parent abstract class
        super(chefName, "Pastry Chef", kitchenManager);
    }

    // Overrides abstract method - demonstrates Polymorphism (Runtime Binding)
    @Override
    protected void cook(Recipe recipe) throws InterruptedException {
        System.out.println("[PastryChef " + getChefName() + "] Baking dessert: " + recipe.getName() + " in the oven (takes " + recipe.getPrepTimeSeconds() + "s)...");
        Thread.sleep(recipe.getPrepTimeSeconds() * 1000L);
    }
}
