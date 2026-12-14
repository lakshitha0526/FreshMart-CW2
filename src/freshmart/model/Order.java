package freshmart.model;

import freshmart.pattern.observer.OrderObserver;
import freshmart.pattern.state.OrderState;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// A delivery order. Orders are only created by OrderBuilder (Builder pattern).
// The order is the SUBJECT in the Observer pattern and the CONTEXT in the
// State pattern: its current OrderState decides what can happen next.
public class Order {

    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final TimeSlot timeSlot;
    private final LocalDateTime placedAt;
    private OrderState state;
    private Invoice invoice;
    private final List<OrderObserver> observers = new ArrayList<>();

    public Order(String orderId, Customer customer, List<OrderItem> items, LocalDate deliveryDate,
                 TimeSlot timeSlot, OrderState initialState) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.state = initialState;
        this.placedAt = LocalDateTime.now();
    }

    // ---------- Observer pattern (subject) ----------

    public void addObserver(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String message) {
        for (OrderObserver observer : observers) {
            observer.update(this, message);
        }
    }

    // ---------- State pattern (context) ----------

    // the current state decides whether the move is allowed
    public void moveToNextStatus() {
        state.next(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public boolean canBeCancelled() {
        return state.canCancel();
    }

    // called only by the state classes; every change notifies the observers
    public void changeState(OrderState newState) {
        String oldStatus = state.getName();
        this.state = newState;
        notifyObservers("Order " + orderId + " status changed from " + oldStatus + " to " + newState.getName() + ".");
    }

    public String getStatus() {
        return state.getName();
    }

    public OrderState getState() {
        return state;
    }

    // ---------- order details ----------

    // product total for each category, used by the pricing strategies
    public Map<String, Double> getCategoryTotals() {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (OrderItem item : items) {
            totals.merge(item.getCategory(), item.getLineTotal(), Double::sum);
        }
        return totals;
    }

    public double getProductTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getLineTotal();
        }
        return total;
    }

    public int getItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }
}
