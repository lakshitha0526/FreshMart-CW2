package freshmart.pattern.decorator;

import java.util.List;

// DECORATOR PATTERN - component interface.
// The bill starts as the product total and each decorator wraps it with one step.
public interface Bill {

    double getTotal();

    // every layer adds its own line, so the invoice can show each step
    List<BillLine> getLines();
}
