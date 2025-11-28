package service;

public class InventorySummary {
    private final int totalItems;
    private final double totalValue;

    public InventorySummary(int totalItems, double totalValue) {
        this.totalItems = totalItems;
        this.totalValue = totalValue;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public double getTotalValue() {
        return totalValue;
    }
}
