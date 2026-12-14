package freshmart.gui;

import freshmart.model.Customer;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

// Account maintenance (update details, change password) and the order notifications
// the customer received through the Observer pattern.
public class AccountPanel extends JPanel implements Refreshable {

    private final FreshMartSystem system;
    private final UserSession session;
    private final JLabel nicLabel = new JLabel();
    private final JTextField nameField = new JTextField(24);
    private final JTextField contactField = new JTextField(24);
    private final JTextField addressField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JPasswordField currentPasswordField = new JPasswordField(24);
    private final JPasswordField newPasswordField = new JPasswordField(24);
    private final DefaultListModel<String> notificationModel = new DefaultListModel<>();
    private final JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
    private final JLabel signedOutLabel = new JLabel("Sign in to manage your account and see your notifications.");

    public AccountPanel(FreshMartSystem system, UserSession session) {
        super(new BorderLayout(8, 8));
        this.system = system;
        this.session = session;
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton saveButton = new JButton("Save details");
        saveButton.addActionListener(e -> saveDetails());
        JButton passwordButton = new JButton("Change password");
        passwordButton.addActionListener(e -> changePassword());

        JPanel forms = new JPanel(new BorderLayout(6, 12));
        forms.add(UiHelper.form("NIC", nicLabel, "Full name", nameField, "Contact number", contactField,
                "Delivery address", addressField, "Email address", emailField), BorderLayout.NORTH);
        JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveRow.add(saveButton);
        forms.add(saveRow, BorderLayout.CENTER);
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.add(UiHelper.form("Current password", currentPasswordField, "New password", newPasswordField),
                BorderLayout.NORTH);
        JPanel passwordRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        passwordRow.add(passwordButton);
        passwordPanel.add(passwordRow, BorderLayout.CENTER);
        forms.add(passwordPanel, BorderLayout.SOUTH);

        JPanel details = new JPanel(new BorderLayout(6, 6));
        details.add(UiHelper.title("My details"), BorderLayout.NORTH);
        details.add(forms, BorderLayout.CENTER);

        JPanel notifications = new JPanel(new BorderLayout(6, 6));
        notifications.add(UiHelper.title("Order notifications"), BorderLayout.NORTH);
        notifications.add(new JScrollPane(new JList<>(notificationModel)), BorderLayout.CENTER);

        content.add(details);
        content.add(notifications);
        add(content, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        removeAll();
        if (!session.isCustomerSignedIn()) {
            add(signedOutLabel, BorderLayout.NORTH);
        } else {
            Customer c = session.getCustomer();
            nicLabel.setText(c.getNic());
            nameField.setText(c.getFullName());
            contactField.setText(c.getContactNumber());
            addressField.setText(c.getDeliveryAddress());
            emailField.setText(c.getEmail());
            notificationModel.clear();
            for (String note : c.getNotifications()) {
                notificationModel.addElement(note);
            }
            add(content, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    private void saveDetails() {
        try {
            system.customers().updateDetails(session.getCustomer(), nameField.getText(), contactField.getText(),
                    addressField.getText(), emailField.getText());
            UiHelper.showInfo(this, "Your details have been updated.");
            session.signInCustomer(session.getCustomer()); // refresh the header name
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void changePassword() {
        try {
            system.customers().changePassword(session.getCustomer(), new String(currentPasswordField.getPassword()),
                    new String(newPasswordField.getPassword()));
            currentPasswordField.setText("");
            newPasswordField.setText("");
            UiHelper.showInfo(this, "Your password has been changed.");
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }
}
