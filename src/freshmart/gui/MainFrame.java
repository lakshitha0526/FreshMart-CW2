package freshmart.gui;

import freshmart.model.Administrator;
import freshmart.model.Customer;
import freshmart.service.FreshMartSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

// Main window. Visitors and customers see the shop; administrators see inventory and all orders.
public class MainFrame extends JFrame {

    private final FreshMartSystem system;
    private final UserSession session = new UserSession(this);
    private final JLabel statusLabel = new JLabel();
    private final JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    private final JTabbedPane tabs = new JTabbedPane();

    // customer screens are made once so the cart is not lost when the user signs in
    private final ShopPanel shopPanel;
    private final OrdersPanel myOrdersPanel;
    private final AccountPanel accountPanel;
    private InventoryPanel inventoryPanel;
    private OrdersPanel allOrdersPanel;
    private Boolean showingAdminTabs;

    public MainFrame(FreshMartSystem system) {
        super("FreshMart Grocery Delivery System");
        this.system = system;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        shopPanel = new ShopPanel(system, session);
        myOrdersPanel = new OrdersPanel(system, session, false);
        accountPanel = new AccountPanel(system, session);

        JLabel brand = new JLabel("FreshMart Grocery Delivery");
        brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        brand.setForeground(UiHelper.BRAND_COLOR);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(statusLabel);
        right.add(headerButtons);
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        // reload the data when a tab is opened
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof Refreshable) {
                ((Refreshable) selected).refresh();
            }
        });

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        userChanged();

        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
    }

    // called after someone signs in or out
    public void userChanged() {
        updateHeader();
        boolean admin = session.isAdmin();
        if (showingAdminTabs == null || showingAdminTabs != admin) {
            rebuildTabs(admin);
        }
        Component selected = tabs.getSelectedComponent();
        if (selected instanceof Refreshable) {
            ((Refreshable) selected).refresh();
        }
    }

    private void rebuildTabs(boolean admin) {
        showingAdminTabs = admin;
        tabs.removeAll();
        if (admin) {
            if (inventoryPanel == null) {
                inventoryPanel = new InventoryPanel(system);
                allOrdersPanel = new OrdersPanel(system, session, true);
            }
            tabs.addTab("Inventory", inventoryPanel);
            tabs.addTab("All Orders", allOrdersPanel);
        } else {
            tabs.addTab("Shop", shopPanel);
            tabs.addTab("My Orders", myOrdersPanel);
            tabs.addTab("My Account", accountPanel);
        }
    }

    private void updateHeader() {
        headerButtons.removeAll();
        if (session.isAdmin()) {
            statusLabel.setText(session.getAdmin().getRole() + ": " + session.getAdmin().getFullName());
            headerButtons.add(button("Log out", session::signOut));
        } else if (session.isCustomerSignedIn()) {
            statusLabel.setText("Signed in as " + session.getCustomer().getFullName()
                    + " (" + session.getCustomer().getRole() + ")");
            headerButtons.add(button("Sign out", session::signOut));
        } else {
            statusLabel.setText("Browsing as visitor");
            headerButtons.add(button("Sign in", this::customerSignIn));
            headerButtons.add(button("Register", this::customerRegister));
            headerButtons.add(button("Admin login", this::adminLogin));
        }
        headerButtons.revalidate();
        headerButtons.repaint();
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void customerSignIn() {
        Customer customer = new LoginDialog(this, system, "Sign in to order and track your groceries.").showDialog();
        if (customer != null) {
            session.signInCustomer(customer);
        }
    }

    private void customerRegister() {
        Customer customer = new RegisterDialog(this, system).showDialog();
        if (customer != null) {
            session.signInCustomer(customer);
        }
    }

    private void adminLogin() {
        Administrator admin = new AdminLoginDialog(this, system).showDialog();
        if (admin != null) {
            session.signInAdmin(admin);
        }
    }
}
