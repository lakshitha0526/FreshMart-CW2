package freshmart.pattern.state;

import freshmart.model.Order;
import freshmart.util.BusinessRuleException;

// Delivered: final state, nothing more can happen to the order.
public class DeliveredState implements OrderState {

    @Override
    public String getName() {
        return "Delivered";
    }

    @Override
    public void next(Order order) {
        throw new BusinessRuleException("Order " + order.getOrderId() + " has already been delivered.");
    }

    @Override
    public void cancel(Order order) {
        throw new BusinessRuleException("Order " + order.getOrderId()
                + " has already been delivered and cannot be cancelled.");
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
