package freshmart.pattern.state;

import freshmart.model.Order;

// STATE PATTERN - state interface.
// Each order status is a class that decides which moves are allowed from it.
public interface OrderState {

    String getName();

    // move the order to the next status in the delivery lifecycle
    void next(Order order);

    // cancel the order (only allowed before it is Out for Delivery)
    void cancel(Order order);

    boolean canCancel();
}
