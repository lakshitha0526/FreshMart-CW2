package freshmart.gui;

import freshmart.model.Administrator;
import freshmart.model.Customer;

// Keeps track of who is using the program: a visitor, a customer or an administrator.
// After a sign in or sign out it tells the main window to update.
public class UserSession {

    private final MainFrame mainFrame;
    private Customer customer;
    private Administrator admin;

    public UserSession(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public void signInCustomer(Customer customer) {
        this.customer = customer;
        this.admin = null;
        mainFrame.userChanged();
    }

    public void signInAdmin(Administrator admin) {
        this.admin = admin;
        this.customer = null;
        mainFrame.userChanged();
    }

    public void signOut() {
        this.customer = null;
        this.admin = null;
        mainFrame.userChanged();
    }

    public boolean isCustomerSignedIn() {
        return customer != null;
    }

    public boolean isAdmin() {
        return admin != null;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Administrator getAdmin() {
        return admin;
    }
}
