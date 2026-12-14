package freshmart.pattern.decorator;

import freshmart.pattern.strategy.PricingStrategyRegistry;

import java.util.Set;

// Step 3: adds the delivery fee. An order is one delivery, so the highest
// delivery fee of the categories in the order is charged (assumption).
public class DeliveryFeeDecorator extends BillDecorator {

    private final Set<String> categories;
    private final PricingStrategyRegistry pricing;

    public DeliveryFeeDecorator(Bill wrappedBill, Set<String> categories, PricingStrategyRegistry pricing) {
        super(wrappedBill);
        this.categories = categories;
        this.pricing = pricing;
    }

    @Override
    public double getAdjustment() {
        double fee = 0;
        for (String category : categories) {
            fee = Math.max(fee, pricing.getStrategy(category).getDeliveryFee());
        }
        return fee;
    }

    @Override
    protected String getLabel() {
        return "Add: delivery fee";
    }
}
