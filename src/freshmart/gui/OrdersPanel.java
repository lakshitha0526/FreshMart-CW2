package freshmart.gui;

import freshmart.model.Order;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Order history. Customers see their own orders and can cancel eligible ones.
// Administrators see all orders and move them to the next status.
public class OrdersPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter PLACED_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final FreshMartSystem system;
    private final UserSession session;
    private final boolean adminView;
    private final DefaultTableModel model = UiHelper.createReadOnlyModel("Order ID", "Customer", "Placed on",
            "Delivery date", "Time slot", "Items", "Final amount (LKR)", "Status");
    private final JTable table = UiHelper.createTable(model);
    private final JLabel infoLabel = new JLabel();
    private List<Order> shownOrders = new ArrayList<>();

    public OrdersPanel(FreshMartSystem system, UserSession session, boolean adminView) {
        super(new BorderLayout(8, 8));
        this.system = system;
        this.session = session;
        this.adminView = adminView;
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton invoiceButton = new JButton("View invoice");
        invoiceButton.addActionListener(e -> viewInvoice());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(invoiceButton);
        if (adminView) {
            JButton nextButton = new JButton("Move to next status");
            nextButton.addActionListener(e -> moveToNextStatus());
            buttons.add(nextButton);
        } else {
            JButton cancelButton = new JButton("Cancel order");
            cancelButton.addActionListener(e -> cancelOrder());
            buttons.add(cancelButton);
        }
        buttons.add(infoLabel);

        add(UiHelper.title(adminView ? "All orders" : "My order history"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        if (adminView) {
            shownOrders = system.orders().getAllOrders();
            infoLabel.setText("Placed -> Out for Delivery -> Delivered. The customer is notified at every change.");
        } else if (session.isCustomerSignedIn()) {
            shownOrders = new ArrayList<>(session.getCustomer().getOrderHistory());
            infoLabel.setText("Orders can be cancelled only while they are Placed (before Out for Delivery).");
        } else {
            shownOrders = new ArrayList<>();
            infoLabel.setText("Sign in to see your orders.");
        }
        model.setRowCount(0);
        for (Order o : shownOrders) {
            model.addRow(new Object[]{o.getOrderId(), o.getCustomer().getFullName(),
                    o.getPlacedAt().format(PLACED_FORMAT), o.getDeliveryDate(), o.getTimeSlot(), o.getItemCount(),
                    String.format("%,.2f", o.getInvoice().getFinalAmount()), o.getStatus()});
        }
    }

    private Order selectedOrder() {
        int row = UiHelper.selectedModelRow(table);
        if (row < 0) {
            UiHelper.showError(this, "Please select an order first.");
            return null;
        }
        return shownOrders.get(row);
    }

    private void viewInvoice() {
        Order order = selectedOrder();
        if (order != null) {
            new InvoiceDialog(this, order.getInvoice()).setVisible(true);
        }
    }

    private void cancelOrder() {
        Order order = selectedOrder();
        if (order == null || !UiHelper.confirm(this, "Cancel order " + order.getOrderId() + "?")) {
            return;
        }
        try {
            system.orders().cancelOrder(session.getCustomer(), order.getOrderId());
            UiHelper.showInfo(this, "Order " + order.getOrderId() + " has been cancelled.");
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
        refresh();
    }

    private void moveToNextStatus() {
        Order order = selectedOrder();
        if (order == null) {
            return;
        }
        try {
            String before = order.getStatus();
            system.orders().moveToNextStatus(order.getOrderId());
            UiHelper.showInfo(this, "Order " + order.getOrderId() + " moved from " + before + " to "
                    + order.getStatus() + ".\n" + order.getCustomer().getFullName() + " has been notified.");
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
        refresh();
    }
}
