package freshmart.gui;

import freshmart.model.Customer;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

// Sign in window for customers (NIC or email + password).
public class LoginDialog extends JDialog {

    private final FreshMartSystem system;
    private final JTextField loginField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private Customer signedInCustomer;

    public LoginDialog(Component parent, FreshMartSystem system, String message) {
        super(SwingUtilities.getWindowAncestor(parent), "Customer sign in", ModalityType.APPLICATION_MODAL);
        this.system = system;

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        content.add(new JLabel(message), BorderLayout.NORTH);
        content.add(UiHelper.form("NIC or email", loginField, "Password", passwordField), BorderLayout.CENTER);

        JButton signIn = new JButton("Sign in");
        signIn.addActionListener(e -> signIn());
        JButton register = new JButton("New customer? Create an account");
        register.addActionListener(e -> switchToRegister());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(register);
        buttons.add(cancel);
        buttons.add(signIn);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(signIn);
        pack();
        setLocationRelativeTo(parent);
    }

    // shows the window and returns the customer who signed in (null if cancelled)
    public Customer showDialog() {
        setVisible(true);
        return signedInCustomer;
    }

    private void signIn() {
        try {
            signedInCustomer = system.customers().signIn(loginField.getText(), new String(passwordField.getPassword()));
            dispose();
        } catch (BusinessRuleException ex) {
            passwordField.setText("");
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void switchToRegister() {
        setVisible(false);
        signedInCustomer = new RegisterDialog(getOwner(), system).showDialog();
        dispose();
    }

    // asks a visitor to sign in or register before placing an order
    public static boolean requireSignIn(Component parent, FreshMartSystem system, UserSession session) {
        Object[] options = {"Sign in", "Create account", "Not now"};
        int choice = JOptionPane.showOptionDialog(parent, "Please sign in or create an account to place your order.",
                "Please sign in", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        Customer customer = null;
        if (choice == 0) {
            customer = new LoginDialog(parent, system, "Welcome back! Sign in to continue.").showDialog();
        } else if (choice == 1) {
            customer = new RegisterDialog(SwingUtilities.getWindowAncestor(parent), system).showDialog();
        }
        if (customer != null) {
            session.signInCustomer(customer);
        }
        return customer != null;
    }
}
