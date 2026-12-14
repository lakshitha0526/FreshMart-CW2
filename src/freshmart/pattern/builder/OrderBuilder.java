package freshmart.pattern.builder;

import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.pattern.state.OrderState;
import freshmart.pattern.state.PlacedState;
import freshmart.pattern.strategy.PricingStrategyRegistry;
import freshmart.util.BusinessRuleException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// BUILDER PATTERN.
// Builds a delivery order step by step (customer, products and quantities,
// delivery date, time slot, initial status). build() checks all the order
// rules first, so an invalid Order object can never be created.
public class OrderBuilder {

    private final PricingStrategyRegistry pricing;
    private final LocalDate today;
    private String orderId;
    private Customer customer;
    // LinkedHashMap: adding the same product twice adds to its quantity, and keeps the order items were added
    private final Map<Product, Integer> selectedProducts = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private TimeSlot timeSlot;
    private OrderState initialState = new PlacedState();

    public OrderBuilder(PricingStrategyRegistry pricing) {
        this(pricing, LocalDate.now());
    }

    // "today" can be passed in so the same-day rule can be tested
    public OrderBuilder(PricingStrategyRegistry pricing, LocalDate today) {
        this.pricing = pricing;
        this.today = today;
    }

    public OrderBuilder orderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public OrderBuilder customer(Customer customer) {
        this.customer = customer;
        return this;
    }

    public OrderBuilder addProduct(Product product, int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleException("Quantity for " + product.getName() + " must be at least 1.");
        }
        selectedProducts.merge(product, quantity, Integer::sum);
        return this;
    }

    public OrderBuilder deliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public OrderBuilder timeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    public OrderBuilder initialState(OrderState initialState) {
        this.initialState = initialState;
        return this;
    }

    // checks every order rule, then creates the order
    public Order build() {
        if (customer == null) {
            throw new BusinessRuleException("Please sign in as a customer to place an order.");
        }
        if (selectedProducts.isEmpty()) {
            throw new BusinessRuleException("An order must contain at least one product.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : selectedProducts.entrySet()) {
            Product product = entry.getKey();
            int quantity = entry.getValue();
            if (!product.isInStock()) {
                throw new BusinessRuleException(product.getName() + " is " + product.getStockStatus()
                        + ". Only In Stock products can be ordered.");
            }
            if (quantity > product.getStockQuantity()) {
                throw new BusinessRuleException("Only " + product.getStockQuantity() + " of "
                        + product.getName() + " are available.");
            }
            items.add(new OrderItem(product, quantity));
        }
        if (deliveryDate == null) {
            throw new BusinessRuleException("Please select a delivery date.");
        }
        if (!deliveryDate.isAfter(today)) {
            throw new BusinessRuleException("Same-day or past delivery is not allowed. "
                    + "The earliest delivery date is " + today.plusDays(1) + ".");
        }
        if (timeSlot == null) {
            throw new BusinessRuleException("Please select a delivery time slot.");
        }
        checkMinimumOrderValue(items);
        if (orderId == null) {
            throw new BusinessRuleException("Order ID is missing.");
        }
        return new Order(orderId, customer, items, deliveryDate, timeSlot, initialState);
    }

    // the order must reach the highest minimum order value of the categories in it (assumption)
    private void checkMinimumOrderValue(List<OrderItem> items) {
        double productTotal = 0;
        double minimum = 0;
        String category = "";
        for (OrderItem item : items) {
            productTotal += item.getLineTotal();
            double categoryMinimum = pricing.getStrategy(item.getCategory()).getMinimumOrderValue();
            if (categoryMinimum > minimum) {
                minimum = categoryMinimum;
                category = item.getCategory();
            }
        }
        if (productTotal < minimum) {
            throw new BusinessRuleException(String.format(
                    "The minimum order value for %s is LKR %,.2f. Your product total is LKR %,.2f.",
                    category, minimum, productTotal));
        }
    }
}
