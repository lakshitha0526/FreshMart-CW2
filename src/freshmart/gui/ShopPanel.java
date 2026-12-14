package freshmart.gui;

import freshmart.model.Order;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.pattern.strategy.PricingStrategy;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Customer shop: browse by category, search by name or ID, fill a cart and place a delivery order.
public class ShopPanel extends JPanel implements Refreshable {

    private final FreshMartSystem system;
    private final UserSession session;
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField searchField = new JTextField(14);
    private final DefaultTableModel productModel =
            UiHelper.createReadOnlyModel("Product ID", "Name", "Category", "Unit Price (LKR)", "Stock Qty", "Stock Status");
    private final JTable productTable = UiHelper.createTable(productModel);
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel cartModel = UiHelper.createReadOnlyModel("ID", "Product", "Qty", "Amount (LKR)");
    private final JTable cartTable = UiHelper.createTable(cartModel);
    private final JSpinner dateSpinner = UiHelper.createDateSpinner(LocalDate.now().plusDays(1));
    private final JComboBox<TimeSlot> slotBox = new JComboBox<>(TimeSlot.values());
    private final JLabel cartTotalLabel = new JLabel();
    private final JLabel rulesLabel = new JLabel();
    // the cart: product -> quantity, in the order the items were added
    private final Map<Product, Integer> cart = new LinkedHashMap<>();
    private List<Product> shownProducts = new ArrayList<>();

    public ShopPanel(FreshMartSystem system, UserSession session) {
        super(new BorderLayout(10, 10));
        this.system = system;
        this.session = session;
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        categoryBox.addItem("All");
        for (String category : system.pricing().getCategoryNames()) {
            categoryBox.addItem(category);
        }
        categoryBox.addActionListener(e -> browseCategory());
        slotBox.setSelectedIndex(-1); // the customer must choose a slot

        // ---- left: product list ----
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filters.add(new JLabel("Category:"));
        filters.add(categoryBox);
        filters.add(new JLabel("   Search name or ID:"));
        filters.add(searchField);
        filters.add(searchButton);

        JButton addButton = new JButton("Add to cart");
        addButton.addActionListener(e -> addToCart());
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addRow.add(new JLabel("Quantity:"));
        addRow.add(quantitySpinner);
        addRow.add(addButton);
        addRow.add(rulesLabel);

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.title("Browse products"), BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);
        JPanel left = new JPanel(new BorderLayout(6, 6));
        left.add(top, BorderLayout.NORTH);
        left.add(new JScrollPane(productTable), BorderLayout.CENTER);
        left.add(addRow, BorderLayout.SOUTH);

        // ---- right: cart and delivery ----
        JButton removeButton = new JButton("Remove item");
        removeButton.addActionListener(e -> removeFromCart());
        JButton clearButton = new JButton("Clear cart");
        clearButton.addActionListener(e -> {
            cart.clear();
            refreshCart();
        });
        JButton placeButton = new JButton("Place order");
        placeButton.addActionListener(e -> placeOrder());

        JPanel cartButtons = new JPanel(new GridLayout(1, 2, 6, 0));
        cartButtons.add(removeButton);
        cartButtons.add(clearButton);
        JPanel delivery = UiHelper.form("Delivery date", dateSpinner, "Time slot", slotBox,
                "Product total", cartTotalLabel);
        JPanel cartSouth = new JPanel(new BorderLayout(6, 6));
        cartSouth.add(cartButtons, BorderLayout.NORTH);
        cartSouth.add(delivery, BorderLayout.CENTER);
        cartSouth.add(placeButton, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(6, 6));
        right.add(UiHelper.title("Your cart"), BorderLayout.NORTH);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setPreferredSize(new Dimension(360, 250));
        right.add(cartScroll, BorderLayout.CENTER);
        right.add(cartSouth, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        browseCategory();
        refreshCart();
    }

    private void browseCategory() {
        String category = (String) categoryBox.getSelectedItem();
        showProducts(system.inventory().getProductsByCategory(category));
        if (category == null || category.equals("All")) {
            rulesLabel.setText("Only In Stock items can be ordered.");
        } else {
            PricingStrategy s = system.pricing().getStrategy(category);
            rulesLabel.setText(String.format("%s: delivery LKR %,.0f, min order LKR %,.0f, discount %.0f%%, tax %.0f%%",
                    category, s.getDeliveryFee(), s.getMinimumOrderValue(), s.getDiscountRate() * 100,
                    s.getTaxRate() * 100));
        }
    }

    private void search() {
        categoryBox.setSelectedItem("All");
        showProducts(system.inventory().search(searchField.getText()));
    }

    private void showProducts(List<Product> products) {
        shownProducts = products;
        productModel.setRowCount(0);
        for (Product p : products) {
            productModel.addRow(new Object[]{p.getProductId(), p.getName(), p.getCategory(),
                    String.format("%,.2f", p.getUnitPrice()), p.getStockQuantity(), p.getStockStatus()});
        }
    }

    private void addToCart() {
        int row = UiHelper.selectedModelRow(productTable);
        if (row < 0) {
            UiHelper.showError(this, "Please select a product first.");
            return;
        }
        Product product = shownProducts.get(row);
        if (!product.isInStock()) {
            UiHelper.showError(this, product.getName() + " is " + product.getStockStatus()
                    + ". Only In Stock products can be ordered.");
            return;
        }
        int quantity = (Integer) quantitySpinner.getValue();
        int alreadyInCart = cart.getOrDefault(product, 0);
        if (alreadyInCart + quantity > product.getStockQuantity()) {
            UiHelper.showError(this, "Only " + product.getStockQuantity() + " of " + product.getName()
                    + " are available.");
            return;
        }
        cart.merge(product, quantity, Integer::sum);
        refreshCart();
    }

    private void removeFromCart() {
        int row = UiHelper.selectedModelRow(cartTable);
        if (row < 0) {
            UiHelper.showError(this, "Please select an item in the cart.");
            return;
        }
        Product product = new ArrayList<>(cart.keySet()).get(row);
        cart.remove(product);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product p = entry.getKey();
            double amount = p.getUnitPrice() * entry.getValue();
            total += amount;
            cartModel.addRow(new Object[]{p.getProductId(), p.getName(), entry.getValue(),
                    String.format("%,.2f", amount)});
        }
        cartTotalLabel.setText(UiHelper.money(total));
    }

    private void placeOrder() {
        if (!session.isCustomerSignedIn() && !LoginDialog.requireSignIn(this, system, session)) {
            return;
        }
        try {
            Order order = system.orders().placeOrder(session.getCustomer(), cart,
                    UiHelper.getDate(dateSpinner), (TimeSlot) slotBox.getSelectedItem());
            cart.clear();
            refresh();
            UiHelper.showInfo(this, "Order " + order.getOrderId() + " has been placed.");
            new InvoiceDialog(this, order.getInvoice()).setVisible(true);
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }
}
