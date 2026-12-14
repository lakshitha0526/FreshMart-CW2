package freshmart.pattern.strategy;

// Concrete strategy for the Household Essentials category (Table 1).
public class HouseholdEssentialsPricingStrategy implements PricingStrategy {

    @Override
    public String getCategoryName() {
        return "Household Essentials";
    }

    @Override
    public double getDeliveryFee() {
        return 500;
    }

    @Override
    public double getMinimumOrderValue() {
        return 4000;
    }

    @Override
    public double getDiscountRate() {
        return 0.10;
    }

    @Override
    public double getTaxRate() {
        return 0.10;
    }
}
