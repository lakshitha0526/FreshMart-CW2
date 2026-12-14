package freshmart.pattern.decorator;

import java.util.ArrayList;
import java.util.List;

// Concrete component: step 1 of the bill, the product total (sum of unit price x quantity).
public class ProductTotalBill implements Bill {

    private final double productTotal;

    public ProductTotalBill(double productTotal) {
        this.productTotal = productTotal;
    }

    @Override
    public double getTotal() {
        return productTotal;
    }

    @Override
    public List<BillLine> getLines() {
        List<BillLine> lines = new ArrayList<>();
        lines.add(new BillLine("Product total", productTotal));
        return lines;
    }
}
