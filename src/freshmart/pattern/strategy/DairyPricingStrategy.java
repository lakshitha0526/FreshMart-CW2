package freshmart.pattern.strategy;

// Concrete strategy for the Dairy category (Table 1).
public class DairyPricingStrategy implements PricingStrategy {

    @Override
    public String getCategoryName() {
        return "Dairy";
    }

    @Override
    public double getDeliveryFee() {
        return 400;
    }

    @Override
    public double getMinimumOrderValue() {
        return 3000;
    }

    @Override
    public double getDiscountRate() {
        return 0.08;
    }

    @Override
    public double getTaxRate() {
        return 0.08;
    }
}
