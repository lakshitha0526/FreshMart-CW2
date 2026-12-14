package freshmart.service;

import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.pattern.builder.OrderBuilder;
import freshmart.pattern.strategy.PricingStrategyRegistry;
import freshmart.util.BusinessRuleException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Places, finds, moves on and cancels orders.
public class OrderManager {

    // LinkedHashMap: O(1) lookup by order ID, listed in the order they were placed
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final PricingStrategyRegistry pricing;
    private final BillingService billing;
    private int nextOrderNumber = 1001;

    public OrderManager(PricingStrategyRegistry pricing, BillingService billing) {
        this.pricing = pricing;
        this.billing = billing;
    }

    // cart: product -> quantity chosen by the customer
    public Order placeOrder(Customer customer, Map<Product, Integer> cart, LocalDate deliveryDate, TimeSlot timeSlot) {
        // Builder pattern: the order is built step by step and checked in build()
        OrderBuilder builder = new OrderBuilder(pricing)
                .orderId("ORD-" + nextOrderNumber)
                .customer(customer)
                .deliveryDate(deliveryDate)
                .timeSlot(timeSlot);
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            builder.addProduct(entry.getKey(), entry.getValue());
        }
        Order order = builder.build();
        nextOrderNumber++;

        // take the items out of stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
        }
        order.setInvoice(billing.generateInvoice(order));
        orders.put(order.getOrderId(), order);
        customer.addOrder(order);

        // Observer pattern: the customer subscribes to their order and is told it was placed
        order.addObserver(customer);
        order.notifyObservers("Order " + order.getOrderId() + " has been placed. Delivery on "
                + order.getDeliveryDate() + " (" + order.getTimeSlot() + ").");
        return order;
    }

    // customer cancels their own order - the State decides if it is allowed
    public void cancelOrder(Customer customer, String orderId) {
        Order order = getOrder(orderId);
        if (order.getCustomer() != customer) {
            throw new BusinessRuleException("You can only cancel your own orders.");
        }
        order.cancel();
        // put the items back in stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
    }

    // administrator moves the order on: Placed -> Out for Delivery -> Delivered
    public void moveToNextStatus(String orderId) {
        getOrder(orderId).moveToNextStatus();
    }

    public Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new BusinessRuleException("No order found with ID " + orderId + ".");
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }
}
