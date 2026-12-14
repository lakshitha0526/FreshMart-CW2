package freshmart.pattern.decorator;

import java.util.List;

// Abstract decorator: wraps another Bill and adds (or takes off) one amount.
public abstract class BillDecorator implements Bill {

    protected final Bill wrappedBill;

    protected BillDecorator(Bill wrappedBill) {
        this.wrappedBill = wrappedBill;
    }

    // the amount this layer adds (negative for a discount)
    public abstract double getAdjustment();

    protected abstract String getLabel();

    @Override
    public double getTotal() {
        return wrappedBill.getTotal() + getAdjustment();
    }

    @Override
    public List<BillLine> getLines() {
        List<BillLine> lines = wrappedBill.getLines();
        lines.add(new BillLine(getLabel(), getAdjustment()));
        return lines;
    }
}
