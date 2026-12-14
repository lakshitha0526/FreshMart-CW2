package freshmart.pattern.strategy;

// Concrete strategy for the Vegetables category (Table 1).
public class VegetablesPricingStrategy implements PricingStrategy {

    @Override
    public String getCategoryName() {
        return "Vegetables";
    }

    @Override
    public double getDeliveryFee() {
        return 300;
    }

    @Override
    public double getMinimumOrderValue() {
        return 2000;
    }

    @Override
    public double getDiscountRate() {
        return 0.05;
    }

    @Override
    public double getTaxRate() {
        return 0.05;
    }
}
