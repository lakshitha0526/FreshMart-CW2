package freshmart.pattern.decorator;

// One line of the bill, e.g. "Delivery fee  +500.00".
public record BillLine(String label, double amount) {
}
