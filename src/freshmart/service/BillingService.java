package freshmart.service;

import freshmart.model.Invoice;
import freshmart.model.Order;
import freshmart.pattern.decorator.Bill;
import freshmart.pattern.decorator.DeliveryFeeDecorator;
import freshmart.pattern.decorator.DiscountDecorator;
import freshmart.pattern.decorator.ProductTotalBill;
import freshmart.pattern.decorator.TaxDecorator;
import freshmart.pattern.strategy.PricingStrategyRegistry;

import java.util.Map;

// Builds the final bill by wrapping decorators in the order of the case study:
// 1 product total -> 2 discount -> 3 delivery fee -> 4 tax -> 5 final amount.
public class BillingService {

    private final PricingStrategyRegistry pricing;

    public BillingService(PricingStrategyRegistry pricing) {
        this.pricing = pricing;
    }

    public Invoice generateInvoice(Order order) {
        Map<String, Double> categoryTotals = order.getCategoryTotals();
        double productTotal = order.getProductTotal();
        boolean discountApplied = DiscountDecorator.isEligible(productTotal);

        // 1. product total
        Bill productBill = new ProductTotalBill(productTotal);
        // 2. discount
        DiscountDecorator discount = new DiscountDecorator(productBill, categoryTotals, pricing);
        // 3. delivery fee
        DeliveryFeeDecorator delivery = new DeliveryFeeDecorator(discount, categoryTotals.keySet(), pricing);
        // 4. tax
        TaxDecorator tax = new TaxDecorator(delivery, categoryTotals, pricing, discountApplied);
        // 5. final payable amount = tax.getTotal()

        return new Invoice("INV-" + order.getOrderId().substring(4), order, tax, productTotal,
                -discount.getAdjustment(), delivery.getAdjustment(), tax.getAdjustment());
    }
}
