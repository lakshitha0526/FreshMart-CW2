package freshmart.gui;

import freshmart.model.Product;
import freshmart.model.StockStatus;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

// Administrator screen: add, update and remove products, update stock and view inventory by category.
public class InventoryPanel extends JPanel implements Refreshable {

    private final FreshMartSystem system;
    private final JComboBox<String> filterBox = new JComboBox<>();
    private final DefaultTableModel model =
            UiHelper.createReadOnlyModel("Product ID", "Name", "Category", "Unit Price (LKR)", "Stock Qty", "Stock Status");
    private final JTable table = UiHelper.createTable(model);
    private final JLabel summaryLabel = new JLabel();
    private final JTextField idField = new JTextField(14);
    private final JTextField nameField = new JTextField(14);
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField priceField = new JTextField(14);
    private final JTextField quantityField = new JTextField(14);
    private final JComboBox<StockStatus> statusBox = new JComboBox<>(StockStatus.values());
    private List<Product> shownProducts;

    public InventoryPanel(FreshMartSystem system) {
        super(new BorderLayout(10, 10));
        this.system = system;
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        filterBox.addItem("All");
        for (String category : system.pricing().getCategoryNames()) {
            filterBox.addItem(category);
            categoryBox.addItem(category);
        }
        filterBox.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterRow.add(new JLabel("View inventory by category:"));
        filterRow.add(filterBox);
        filterRow.add(summaryLabel);
        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.title("Product inventory"), BorderLayout.NORTH);
        top.add(filterRow, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 6, 6));
        buttons.add(button("Add product", this::addProduct));
        buttons.add(button("Update details", this::updateProduct));
        buttons.add(button("Update stock qty", this::updateStock));
        buttons.add(button("Set stock status", this::updateStatus));
        buttons.add(button("Remove product", this::removeProduct));
        buttons.add(button("Clear form", this::clearForm));

        JPanel form = new JPanel(new BorderLayout(6, 10));
        form.add(UiHelper.title("Product details"), BorderLayout.NORTH);
        form.add(UiHelper.form("Product ID", idField, "Name", nameField, "Category", categoryBox,
                "Unit price (LKR)", priceField, "Stock quantity", quantityField, "Stock status", statusBox),
                BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);
        JPanel east = new JPanel(new BorderLayout());
        east.add(form, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(east, BorderLayout.EAST);
        refresh();
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    @Override
    public void refresh() {
        shownProducts = system.inventory().getProductsByCategory((String) filterBox.getSelectedItem());
        model.setRowCount(0);
        int low = 0;
        int out = 0;
        for (Product p : shownProducts) {
            model.addRow(new Object[]{p.getProductId(), p.getName(), p.getCategory(),
                    String.format("%,.2f", p.getUnitPrice()), p.getStockQuantity(), p.getStockStatus()});
            if (p.getStockStatus() == StockStatus.LOW_STOCK) {
                low++;
            } else if (p.getStockStatus() == StockStatus.OUT_OF_STOCK) {
                out++;
            }
        }
        summaryLabel.setText("   " + shownProducts.size() + " products, " + low + " low stock, "
                + out + " out of stock");
    }

    private void fillForm() {
        int row = UiHelper.selectedModelRow(table);
        if (row < 0) {
            return;
        }
        Product p = shownProducts.get(row);
        idField.setText(p.getProductId());
        nameField.setText(p.getName());
        categoryBox.setSelectedItem(p.getCategory());
        priceField.setText(String.valueOf(p.getUnitPrice()));
        quantityField.setText(String.valueOf(p.getStockQuantity()));
        statusBox.setSelectedItem(p.getStockStatus());
    }

    private void clearForm() {
        table.clearSelection();
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    private double price() {
        try {
            return Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("Unit price must be a number.");
        }
    }

    private int quantity() {
        try {
            return Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("Stock quantity must be a whole number.");
        }
    }

    // runs an admin action, refreshes the table and shows the result
    private void run(Runnable action, String successMessage) {
        try {
            action.run();
            refresh();
            UiHelper.showInfo(this, successMessage);
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void addProduct() {
        run(() -> system.inventory().addProduct(idField.getText(), nameField.getText(),
                (String) categoryBox.getSelectedItem(), price(), quantity()), "Product added.");
    }

    private void updateProduct() {
        run(() -> system.inventory().updateProduct(idField.getText(), nameField.getText(),
                (String) categoryBox.getSelectedItem(), price()), "Product details updated.");
    }

    private void removeProduct() {
        if (UiHelper.confirm(this, "Remove product " + idField.getText() + "?")) {
            run(() -> system.inventory().removeProduct(idField.getText()), "Product removed.");
            clearForm();
        }
    }

    private void updateStock() {
        run(() -> system.inventory().updateStockQuantity(idField.getText(), quantity()),
                "Stock quantity updated. The stock status was set from the new quantity.");
    }

    private void updateStatus() {
        run(() -> system.inventory().updateStockStatus(idField.getText(), (StockStatus) statusBox.getSelectedItem()),
                "Stock status updated.");
    }
}
