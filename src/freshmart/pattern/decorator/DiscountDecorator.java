package freshmart.pattern.decorator;

import freshmart.pattern.strategy.PricingStrategyRegistry;

import java.util.Map;

// Step 2: takes off the category discount when the order value is over LKR 10,000.
// Each category's products get that category's discount rate.
public class DiscountDecorator extends BillDecorator {

    public static final double DISCOUNT_THRESHOLD = 10_000;

    private final Map<String, Double> categoryTotals;
    private final PricingStrategyRegistry pricing;

    public DiscountDecorator(Bill wrappedBill, Map<String, Double> categoryTotals, PricingStrategyRegistry pricing) {
        super(wrappedBill);
        this.categoryTotals = categoryTotals;
        this.pricing = pricing;
    }

    public static boolean isEligible(double productTotal) {
        return productTotal > DISCOUNT_THRESHOLD; // must EXCEED 10,000
    }

    @Override
    public double getAdjustment() {
        if (!isEligible(wrappedBill.getTotal())) {
            return 0;
        }
        double discount = 0;
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            discount += pricing.getStrategy(entry.getKey()).calculateDiscount(entry.getValue());
        }
        return -discount;
    }

    @Override
    protected String getLabel() {
        return isEligible(wrappedBill.getTotal())
                ? "Less: category discount (order over LKR 10,000)"
                : "Less: discount (not eligible, order not over LKR 10,000)";
    }
}
