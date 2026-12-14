package freshmart.model;

// One line of an order. The name, category and price are copied when the order is
// placed so the invoice does not change if the admin edits the product later.
public class OrderItem {

    private final Product product;
    private final String productName;
    private final String category;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductId() {
        return product.getProductId();
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
