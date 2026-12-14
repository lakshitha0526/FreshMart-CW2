package freshmart.pattern.observer;

import freshmart.model.Order;

// OBSERVER PATTERN - observer interface.
// Anything that wants to hear about order status changes implements this.
// Customer implements it, so customers are told automatically.
public interface OrderObserver {

    void update(Order order, String message);
}
