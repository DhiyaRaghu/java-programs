package kitchen.model;

import java.util.Map;

public class Recipe {
    private final String name;
    private final Map<String, Double> ingredientsRequired;
    private final int prepTimeSeconds;

    public Recipe(String name, Map<String, Double> ingredientsRequired, int prepTimeSeconds) {
        this.name = name;
        this.ingredientsRequired = ingredientsRequired;
        this.prepTimeSeconds = prepTimeSeconds;
    }

    public String getName() {
        return name;
    }

    public Map<String, Double> getIngredientsRequired() {
        return ingredientsRequired;
    }

    public int getPrepTimeSeconds() {
        return prepTimeSeconds;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(" (Prep: ").append(prepTimeSeconds).append("s) - Ingredients: ");
        ingredientsRequired.forEach((ing, qty) -> sb.append(ing).append(" (").append(qty).append("), "));
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2); // remove last comma
        }
        return sb.toString();
    }
}
