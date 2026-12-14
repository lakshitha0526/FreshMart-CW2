package freshmart.util;

// Thrown when a business rule is broken (e.g. ordering an item that is not In Stock).
// The message is shown to the user in a pop-up.
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
