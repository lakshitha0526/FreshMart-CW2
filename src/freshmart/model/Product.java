package freshmart.model;

// A product sold by FreshMart. The category name links the product to its
// pricing strategy (delivery fee, minimum order, discount and tax).
public class Product {

    private final String productId;
    private String name;
    private String category;
    private double unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(String productId, String name, String category, double unitPrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        setStockQuantity(stockQuantity);
    }

    // changing the quantity also updates the stock status
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.stockStatus = StockStatus.fromQuantity(stockQuantity);
    }

    // the admin can also set the status by hand (e.g. mark damaged stock Out of Stock)
    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public boolean isInStock() {
        return stockStatus == StockStatus.IN_STOCK;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    @Override
    public String toString() {
        return productId + " - " + name;
    }
}
