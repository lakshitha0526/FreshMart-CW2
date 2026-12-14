package freshmart.pattern.state;

import freshmart.model.Order;

// Placed: the order has been accepted. It can go Out for Delivery or be cancelled.
public class PlacedState implements OrderState {

    @Override
    public String getName() {
        return "Placed";
    }

    @Override
    public void next(Order order) {
        order.changeState(new OutForDeliveryState());
    }

    @Override
    public void cancel(Order order) {
        order.changeState(new CancelledState());
    }

    @Override
    public boolean canCancel() {
        return true;
    }
}
