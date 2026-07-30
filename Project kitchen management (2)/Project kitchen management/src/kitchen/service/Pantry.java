package kitchen.service;

import kitchen.model.Ingredient;
import kitchen.model.Order;
import kitchen.model.Recipe;

import java.util.*;

public class Pantry {
    private Map<String, Ingredient> stock = new HashMap<>();
    private Map<String, Double> wasted = new HashMap<>();

    public synchronized void addIngredient(Ingredient ing) {
        String key = ing.getName().toLowerCase();
        if (stock.containsKey(key)) {
            Ingredient existing = stock.get(key);
            // Add the new quantity to existing stock
            existing.setQuantity(existing.getQuantity() + ing.getQuantity());
        } else {
            stock.put(key, ing);
        }
    }

    public synchronized Map<String, Ingredient> getStock() {
        return stock;
    }

    /**
     * Deducts required ingredients for the order if all are available.
     * Returns true if successful, false if ingredients are insufficient.
     */
    public synchronized boolean consumeIngredientsForOrder(Order order) {
        // 1. Calculate total ingredients needed for the entire order
        Map<String, Double> required = new HashMap<>();
        for (Recipe recipe : order.getRecipes()) {
            for (Map.Entry<String, Double> entry : recipe.getIngredientsRequired().entrySet()) {
                String name = entry.getKey().toLowerCase();
                double qty = entry.getValue();
                required.put(name, required.getOrDefault(name, 0.0) + qty);
            }
        }

        // 2. Verify all ingredients are in stock and not expired
        for (Map.Entry<String, Double> entry : required.entrySet()) {
            String name = entry.getKey();
            double qtyNeeded = entry.getValue();

            Ingredient ing = stock.get(name);
            if (ing == null || ing.isExpired() || ing.getQuantity() < qtyNeeded) {
                return false; // Insufficient stock or expired
            }
        }

        // 3. Deduct the quantities
        for (Map.Entry<String, Double> entry : required.entrySet()) {
            String name = entry.getKey();
            double qtyNeeded = entry.getValue();

            Ingredient ing = stock.get(name);
            ing.setQuantity(ing.getQuantity() - qtyNeeded);
        }

        return true;
    }

    /**
     * Checks pantry for expired stock, discards them and logs the waste.
     */
    public synchronized List<Ingredient> discardExpiredIngredients() {
        List<Ingredient> expired = new ArrayList<>();
        Iterator<Map.Entry<String, Ingredient>> iterator = stock.entrySet().iterator();
        
        while (iterator.hasNext()) {
            Map.Entry<String, Ingredient> entry = iterator.next();
            Ingredient ing = entry.getValue();
            if (ing.isExpired()) {
                expired.add(ing);
                wasted.put(ing.getName(), wasted.getOrDefault(ing.getName(), 0.0) + ing.getQuantity());
                iterator.remove(); // Remove from active stock
            }
        }
        return expired;
    }

    public synchronized Map<String, Double> getInventorySummary() {
        Map<String, Double> summary = new TreeMap<>();
        for (Ingredient ing : stock.values()) {
            if (!ing.isExpired() && ing.getQuantity() > 0) {
                summary.put(ing.getName(), ing.getQuantity());
            }
        }
        return summary;
    }

    public synchronized Map<String, Double> getWastedIngredients() {
        return new TreeMap<>(wasted);
    }
}
