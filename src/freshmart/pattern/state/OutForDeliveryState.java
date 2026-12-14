package freshmart.pattern.state;

import freshmart.model.Order;
import freshmart.util.BusinessRuleException;

// Out for Delivery: the order is on its way. It can only be delivered now - cancelling is blocked.
public class OutForDeliveryState implements OrderState {

    @Override
    public String getName() {
        return "Out for Delivery";
    }

    @Override
    public void next(Order order) {
        order.changeState(new DeliveredState());
    }

    @Override
    public void cancel(Order order) {
        throw new BusinessRuleException("Order " + order.getOrderId()
                + " is already Out for Delivery and can no longer be cancelled.");
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
