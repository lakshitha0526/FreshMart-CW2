package freshmart.gui;

import freshmart.model.Customer;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

// Registration window. Asks for every detail the case study requires.
public class RegisterDialog extends JDialog {

    private final FreshMartSystem system;
    private final JTextField nicField = new JTextField(24);
    private final JTextField nameField = new JTextField(24);
    private final JTextField contactField = new JTextField(24);
    private final JTextField addressField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JPasswordField confirmField = new JPasswordField(24);
    private Customer registered;

    public RegisterDialog(java.awt.Component parent, FreshMartSystem system) {
        this(parent instanceof Window ? (Window) parent : javax.swing.SwingUtilities.getWindowAncestor(parent), system);
    }

    public RegisterDialog(Window owner, FreshMartSystem system) {
        super(owner, "Create a customer account", ModalityType.APPLICATION_MODAL);
        this.system = system;

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        content.add(new JLabel("All fields are required."), BorderLayout.NORTH);
        content.add(UiHelper.form(
                "NIC", nicField,
                "Full name", nameField,
                "Contact number", contactField,
                "Delivery address", addressField,
                "Email address", emailField,
                "Password (min 6)", passwordField,
                "Confirm password", confirmField), BorderLayout.CENTER);

        JButton create = new JButton("Create account");
        create.addActionListener(e -> register());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(create);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(create);
        pack();
        setLocationRelativeTo(owner);
    }

    public Customer showDialog() {
        setVisible(true);
        return registered;
    }

    private void register() {
        try {
            String password = new String(passwordField.getPassword());
            if (!password.equals(new String(confirmField.getPassword()))) {
                throw new BusinessRuleException("The two passwords do not match.");
            }
            registered = system.customers().register(nicField.getText(), nameField.getText(), contactField.getText(),
                    addressField.getText(), emailField.getText(), password);
            UiHelper.showInfo(this, "Welcome to FreshMart, " + registered.getFullName() + "! Your account is ready.");
            dispose();
        } catch (BusinessRuleException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }
}
