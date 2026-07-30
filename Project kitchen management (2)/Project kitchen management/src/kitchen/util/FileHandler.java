package kitchen.util;

import kitchen.model.Ingredient;
import kitchen.model.Recipe;
import kitchen.model.StorageType;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FileHandler {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static List<Recipe> loadMenu(String filePath) {
        List<Recipe> recipes = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[ERROR] Menu file not found: " + filePath);
            return recipes;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String currentDishName = null;
            int prepTime = 0;
            Map<String, Double> ingredients = new HashMap<>();

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.equals("---")) {
                    if (currentDishName != null) {
                        recipes.add(new Recipe(currentDishName, ingredients, prepTime));
                        ingredients = new HashMap<>();
                        currentDishName = null;
                    }
                } else if (line.startsWith("DISH:")) {
                    String data = line.substring(5).trim();
                    String[] parts = data.split("\\|");
                    currentDishName = parts[0].trim();
                    if (parts.length > 1) {
                        String timePart = parts[1].trim();
                        if (timePart.startsWith("prepTimeSeconds:")) {
                            prepTime = Integer.parseInt(timePart.substring("prepTimeSeconds:".length()).trim());
                        }
                    }
                } else if (line.startsWith("REQUIRE:")) {
                    String data = line.substring(8).trim();
                    String[] parts = data.split("\\|");
                    if (parts.length == 2) {
                        String name = parts[0].trim();
                        double quantity = Double.parseDouble(parts[1].trim());
                        ingredients.put(name, quantity);
                    }
                }
            }
            if (currentDishName != null) {
                recipes.add(new Recipe(currentDishName, ingredients, prepTime));
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("[ERROR] Failed to load menu: " + e.getMessage());
        }

        return recipes;
    }

    public static List<Ingredient> loadInventory(String filePath) {
        List<Ingredient> inventory = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[ERROR] Inventory file not found: " + filePath);
            return inventory;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    try {
                        String name = parts[0].trim();
                        double quantity = Double.parseDouble(parts[1].trim());
                        String unit = parts[2].trim();
                        LocalDate expDate = LocalDate.parse(parts[3].trim(), DATE_FORMATTER);
                        StorageType type = StorageType.valueOf(parts[4].trim().toUpperCase());

                        inventory.add(new Ingredient(name, quantity, unit, expDate, type));
                    } catch (Exception e) {
                        System.out.println("[ERROR] Skipping bad inventory line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Failed to load inventory: " + e.getMessage());
        }

        return inventory;
    }
}
