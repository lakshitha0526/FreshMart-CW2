package freshmart.pattern.decorator;

import freshmart.pattern.strategy.PricingStrategy;
import freshmart.pattern.strategy.PricingStrategyRegistry;

import java.util.Map;

// Step 4: adds tax using each category's tax rate.
// Tax is charged on the product value after the discount (assumption).
public class TaxDecorator extends BillDecorator {

    private final Map<String, Double> categoryTotals;
    private final PricingStrategyRegistry pricing;
    private final boolean discountApplied;

    public TaxDecorator(Bill wrappedBill, Map<String, Double> categoryTotals,
                        PricingStrategyRegistry pricing, boolean discountApplied) {
        super(wrappedBill);
        this.categoryTotals = categoryTotals;
        this.pricing = pricing;
        this.discountApplied = discountApplied;
    }

    @Override
    public double getAdjustment() {
        double tax = 0;
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            PricingStrategy strategy = pricing.getStrategy(entry.getKey());
            double taxable = entry.getValue();
            if (discountApplied) {
                taxable -= strategy.calculateDiscount(taxable);
            }
            tax += strategy.calculateTax(taxable);
        }
        return tax;
    }

    @Override
    protected String getLabel() {
        return "Add: tax (category tax rates)";
    }
}
