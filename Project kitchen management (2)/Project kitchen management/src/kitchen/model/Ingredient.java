package kitchen.model;

import java.time.LocalDate;

public class Ingredient {
    private final String name;
    private double quantity;
    private final String unit;
    private final LocalDate expirationDate;
    private final StorageType storageType;

    public Ingredient(String name, double quantity, String unit, LocalDate expirationDate, StorageType storageType) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.expirationDate = expirationDate;
        this.storageType = storageType;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public StorageType getStorageType() {
        return storageType;
    }

    public boolean isExpired() {
        return expirationDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return String.format("%s: %.1f %s (Expires: %s, Location: %s)",
                name, quantity, unit, expirationDate.toString(), storageType);
    }
}
