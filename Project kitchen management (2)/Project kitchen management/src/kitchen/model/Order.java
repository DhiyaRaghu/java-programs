package kitchen.model;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private int orderId;
    private int tableNumber;
    private List<Recipe> recipes;
    private boolean isVIP;
    private OrderStatus status;
    private LocalDateTime timestamp;

    public Order(int orderId, int tableNumber, List<Recipe> recipes, boolean isVIP) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.recipes = recipes;
        this.isVIP = isVIP;
        this.status = OrderStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public boolean isVIP() {
        return isVIP;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Recipe r : recipes) {
            sb.append(r.getName()).append(", ");
        }
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
        return "Order #" + orderId + " (Table " + tableNumber + ")" + (isVIP ? " *VIP*" : "") + " [" + status + "] Items: " + sb.toString();
    }
}
