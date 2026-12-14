package freshmart.pattern.strategy;

// Concrete strategy for the Fruits category (Table 1).
public class FruitsPricingStrategy implements PricingStrategy {

    @Override
    public String getCategoryName() {
        return "Fruits";
    }

    @Override
    public double getDeliveryFee() {
        return 350;
    }

    @Override
    public double getMinimumOrderValue() {
        return 2500;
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
