package freshmart.pattern.strategy;

// STRATEGY PATTERN - strategy interface.
// Each product category has its own delivery fee, minimum order value,
// discount rate and tax rate (Table 1). The billing code only talks to this
// interface, so a new category is added by writing one new class.
public interface PricingStrategy {

    String getCategoryName();

    double getDeliveryFee();

    double getMinimumOrderValue();

    double getDiscountRate();

    double getTaxRate();

    default double calculateDiscount(double amount) {
        return amount * getDiscountRate();
    }

    default double calculateTax(double amount) {
        return amount * getTaxRate();
    }
}
