package freshmart.model;

import freshmart.pattern.decorator.Bill;
import freshmart.pattern.decorator.BillLine;

import java.time.format.DateTimeFormatter;

// Invoice for an order. The amounts come from the decorated Bill.
public class Invoice {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String invoiceNumber;
    private final Order order;
    private final Bill bill;
    private final double productTotal;
    private final double discount;
    private final double deliveryFee;
    private final double tax;

    public Invoice(String invoiceNumber, Order order, Bill bill, double productTotal,
                   double discount, double deliveryFee, double tax) {
        this.invoiceNumber = invoiceNumber;
        this.order = order;
        this.bill = bill;
        this.productTotal = productTotal;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
        this.tax = tax;
    }

    // the invoice as plain text, used by the invoice window and the console
    public String toText() {
        Customer c = order.getCustomer();
        StringBuilder sb = new StringBuilder();
        String line = "-".repeat(78) + "\n";
        sb.append("                         FRESHMART GROCERY DELIVERY\n");
        sb.append("                                  INVOICE\n");
        sb.append(line);
        sb.append(String.format("Invoice No : %-25s Order ID : %s%n", invoiceNumber, order.getOrderId()));
        sb.append(String.format("Placed on  : %-25s Status   : %s%n", order.getPlacedAt().format(DATE_TIME), order.getStatus()));
        sb.append(String.format("Delivery   : %s, %s%n", order.getDeliveryDate(), order.getTimeSlot()));
        sb.append(line);
        sb.append("CUSTOMER DETAILS\n");
        sb.append(String.format("Name       : %s%n", c.getFullName()));
        sb.append(String.format("NIC        : %s%n", c.getNic()));
        sb.append(String.format("Contact    : %s%n", c.getContactNumber()));
        sb.append(String.format("Email      : %s%n", c.getEmail()));
        sb.append(String.format("Address    : %s%n", c.getDeliveryAddress()));
        sb.append(line);
        sb.append(String.format("%-7s %-22s %-21s %10s %4s %11s%n", "ID", "Product", "Category", "Unit Price", "Qty", "Amount"));
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%-7s %-22s %-21s %,10.2f %4d %,11.2f%n", item.getProductId(),
                    cut(item.getProductName(), 22), item.getCategory(), item.getUnitPrice(),
                    item.getQuantity(), item.getLineTotal()));
        }
        sb.append(line);
        // one line for each layer of the decorated bill
        for (BillLine billLine : bill.getLines()) {
            sb.append(String.format("%-63s %,14.2f%n", billLine.label(), billLine.amount()));
        }
        sb.append(line);
        sb.append(String.format("%-63s %,14.2f%n", "FINAL PAYABLE AMOUNT (LKR)", getFinalAmount()));
        sb.append(line);
        return sb.toString();
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public Order getOrder() {
        return order;
    }

    public double getProductTotal() {
        return productTotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTax() {
        return tax;
    }

    public double getFinalAmount() {
        return bill.getTotal();
    }
}
