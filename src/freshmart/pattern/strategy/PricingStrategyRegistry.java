package freshmart.pattern.strategy;

import freshmart.util.BusinessRuleException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Holds one pricing strategy per category name. The bill and the order builder
// ask the registry for the right strategy, so they never use if/else on categories.
public class PricingStrategyRegistry {

    // LinkedHashMap: fast lookup by category name and keeps the Table 1 order for the menus
    private final Map<String, PricingStrategy> strategies = new LinkedHashMap<>();

    // registry with the four categories from Table 1
    public static PricingStrategyRegistry withDefaultCategories() {
        PricingStrategyRegistry registry = new PricingStrategyRegistry();
        registry.register(new VegetablesPricingStrategy());
        registry.register(new FruitsPricingStrategy());
        registry.register(new DairyPricingStrategy());
        registry.register(new HouseholdEssentialsPricingStrategy());
        return registry;
    }

    // a new category only needs a new strategy class and one register() call
    public void register(PricingStrategy strategy) {
        strategies.put(strategy.getCategoryName(), strategy);
    }

    public PricingStrategy getStrategy(String category) {
        PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new BusinessRuleException("Unknown product category: " + category);
        }
        return strategy;
    }

    public boolean hasCategory(String category) {
        return strategies.containsKey(category);
    }

    public List<String> getCategoryNames() {
        return new ArrayList<>(strategies.keySet());
    }
}
