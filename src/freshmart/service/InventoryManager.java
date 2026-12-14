package freshmart.service;

import freshmart.model.Product;
import freshmart.model.StockStatus;
import freshmart.pattern.strategy.PricingStrategyRegistry;
import freshmart.util.BusinessRuleException;
import freshmart.util.InputValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Administrator functions for products: add, update, remove, stock and viewing by category.
public class InventoryManager {

    // LinkedHashMap: O(1) lookup by product ID, keeps products in the order they were added
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final PricingStrategyRegistry pricing;

    public InventoryManager(PricingStrategyRegistry pricing) {
        this.pricing = pricing;
    }

    public Product addProduct(String productId, String name, String category, double unitPrice, int quantity) {
        String id = InputValidator.required(productId, "Product ID").toUpperCase();
        if (products.containsKey(id)) {
            throw new BusinessRuleException("Product ID " + id + " already exists.");
        }
        checkCategory(category);
        Product product = new Product(id, InputValidator.required(name, "Product name"), category,
                InputValidator.positivePrice(unitPrice), InputValidator.stockQuantity(quantity));
        products.put(id, product);
        return product;
    }

    public void updateProduct(String productId, String name, String category, double unitPrice) {
        Product product = getProduct(productId);
        checkCategory(category);
        product.setName(InputValidator.required(name, "Product name"));
        product.setCategory(category);
        product.setUnitPrice(InputValidator.positivePrice(unitPrice));
    }

    public void removeProduct(String productId) {
        Product product = getProduct(productId);
        products.remove(product.getProductId());
    }

    // sets the quantity; the stock status is worked out from it
    public void updateStockQuantity(String productId, int quantity) {
        getProduct(productId).setStockQuantity(InputValidator.stockQuantity(quantity));
    }

    // manual status change by the admin
    public void updateStockStatus(String productId, StockStatus status) {
        Product product = getProduct(productId);
        if (status != StockStatus.OUT_OF_STOCK && product.getStockQuantity() == 0) {
            throw new BusinessRuleException("A product with 0 items cannot be " + status + ".");
        }
        product.setStockStatus(status);
    }

    public Product getProduct(String productId) {
        Product product = productId == null ? null : products.get(productId.trim().toUpperCase());
        if (product == null) {
            throw new BusinessRuleException("No product found with ID " + productId + ".");
        }
        return product;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    // "All" or null returns every product
    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.equals("All")) {
            return getAllProducts();
        }
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getCategory().equals(category)) {
                result.add(product);
            }
        }
        return result;
    }

    // exact product ID match, or the name contains the text (not case sensitive)
    public List<Product> search(String text) {
        String query = text == null ? "" : text.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        if (query.isEmpty()) {
            return getAllProducts();
        }
        for (Product product : products.values()) {
            if (product.getProductId().equalsIgnoreCase(query) || product.getName().toLowerCase().contains(query)) {
                result.add(product);
            }
        }
        return result;
    }

    private void checkCategory(String category) {
        if (!pricing.hasCategory(category)) {
            throw new BusinessRuleException("Please choose a valid category.");
        }
    }
}
