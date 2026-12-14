package freshmart.pattern.state;

import freshmart.model.Order;
import freshmart.util.BusinessRuleException;

// Cancelled: final state, the order cannot move any further.
public class CancelledState implements OrderState {

    @Override
    public String getName() {
        return "Cancelled";
    }

    @Override
    public void next(Order order) {
        throw new BusinessRuleException("Order " + order.getOrderId() + " is cancelled and cannot be delivered.");
    }

    @Override
    public void cancel(Order order) {
        throw new BusinessRuleException("Order " + order.getOrderId() + " is already cancelled.");
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
