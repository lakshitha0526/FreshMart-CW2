package freshmart.model;

// Common details shared by customers and administrators (abstraction + inheritance).
public abstract class Person {

    private String fullName;
    private String email;
    private String contactNumber;

    protected Person(String fullName, String email, String contactNumber) {
        this.fullName = fullName;
        this.email = email;
        this.contactNumber = contactNumber;
    }

    // each subclass says what type of user it is (polymorphism)
    public abstract String getRole();

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
}
