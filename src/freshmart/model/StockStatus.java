package freshmart.model;

// Stock status of a product. Only IN_STOCK products can be ordered.
public enum StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    // 10 or fewer items left counts as low stock (assumption)
    public static final int LOW_STOCK_LIMIT = 10;

    private final String label;

    StockStatus(String label) {
        this.label = label;
    }

    // works out the status from the quantity left
    public static StockStatus fromQuantity(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        return quantity <= LOW_STOCK_LIMIT ? LOW_STOCK : IN_STOCK;
    }

    @Override
    public String toString() {
        return label;
    }
}
