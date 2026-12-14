package freshmart.util;

import java.util.regex.Pattern;

// Checks the format of the values typed in by users.
public final class InputValidator {

    // old NIC: 9 digits + V/X, new NIC: 12 digits
    private static final Pattern NIC = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");
    // Sri Lankan mobile/landline: 10 digits starting with 0
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private InputValidator() {
    }

    public static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(fieldName + " is required.");
        }
        return value.trim();
    }

    public static String nic(String value) {
        String nic = required(value, "NIC").toUpperCase();
        if (!NIC.matcher(nic).matches()) {
            throw new BusinessRuleException("NIC must be 9 digits followed by V or X, or 12 digits.");
        }
        return nic;
    }

    public static String phone(String value) {
        String phone = required(value, "Contact number").replace(" ", "");
        if (!PHONE.matcher(phone).matches()) {
            throw new BusinessRuleException("Contact number must have 10 digits and start with 0.");
        }
        return phone;
    }

    public static String email(String value) {
        String email = required(value, "Email address").toLowerCase();
        if (!EMAIL.matcher(email).matches()) {
            throw new BusinessRuleException("Email address is not valid.");
        }
        return email;
    }

    public static String password(String value) {
        String password = required(value, "Password");
        if (password.length() < 6) {
            throw new BusinessRuleException("Password must have at least 6 characters.");
        }
        return password;
    }

    public static double positivePrice(double price) {
        if (price <= 0) {
            throw new BusinessRuleException("Unit price must be more than 0.");
        }
        return price;
    }

    public static int stockQuantity(int quantity) {
        if (quantity < 0) {
            throw new BusinessRuleException("Stock quantity cannot be negative.");
        }
        return quantity;
    }
}
