package freshmart.model;

// FreshMart staff member who manages the products and moves orders through delivery.
public class Administrator extends Person {

    private final String username;
    private final String password;

    public Administrator(String username, String password, String fullName, String email, String contactNumber) {
        super(fullName, email, contactNumber);
        this.username = username;
        this.password = password;
    }

    public boolean checkLogin(String username, String password) {
        return this.username.equalsIgnoreCase(username) && this.password.equals(password);
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getRole() {
        return "Administrator";
    }
}
