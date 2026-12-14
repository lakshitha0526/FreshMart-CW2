package freshmart.gui;

import freshmart.model.Administrator;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

// Log in window for FreshMart administrators.
public class AdminLoginDialog extends JDialog {

    private final FreshMartSystem system;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private Administrator admin;

    public AdminLoginDialog(Component parent, FreshMartSystem system) {
        super(SwingUtilities.getWindowAncestor(parent), "Administrator login", ModalityType.APPLICATION_MODAL);
        this.system = system;

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        content.add(UiHelper.form("Username", usernameField, "Password", passwordField), BorderLayout.CENTER);

        JButton login = new JButton("Log in");
        login.addActionListener(e -> login());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(login);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(login);
        pack();
        setLocationRelativeTo(parent);
    }

    public Administrator showDialog() {
        setVisible(true);
        return admin;
    }

    private void login() {
        try {
            admin = system.adminLogin(usernameField.getText().trim(), new String(passwordField.getPassword()));
            dispose();
        } catch (BusinessRuleException ex) {
            passwordField.setText("");
            UiHelper.showError(this, ex.getMessage());
        }
    }
}
