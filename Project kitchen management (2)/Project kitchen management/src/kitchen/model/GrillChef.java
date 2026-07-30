package kitchen.model;

import kitchen.service.KitchenManager;

// Concrete Subclass - demonstrates Inheritance (extends Chef)
public class GrillChef extends Chef {

    public GrillChef(String chefName, KitchenManager kitchenManager) {
        // Calls the constructor of the parent abstract class
        super(chefName, "Grill Chef", kitchenManager);
    }

    // Overrides abstract method - demonstrates Polymorphism (Runtime Binding)
    @Override
    protected void cook(Recipe recipe) throws InterruptedException {
        System.out.println("[GrillChef " + getChefName() + "] Grilling " + recipe.getName() + " on the stove (takes " + recipe.getPrepTimeSeconds() + "s)...");
        Thread.sleep(recipe.getPrepTimeSeconds() * 1000L);
    }
}
