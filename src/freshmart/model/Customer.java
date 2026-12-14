package freshmart.model;

import freshmart.pattern.observer.OrderObserver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A registered customer. A customer is also an OBSERVER of their own orders:
// every time an order's status changes the order calls update() and the
// customer receives a notification automatically.
public class Customer extends Person implements OrderObserver {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String nic;
    private String deliveryAddress;
    private String password;
    private final List<Order> orderHistory = new ArrayList<>();
    private final List<String> notifications = new ArrayList<>();

    public Customer(String nic, String fullName, String contactNumber, String deliveryAddress,
                    String email, String password) {
        super(fullName, email, contactNumber);
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
        this.password = password;
    }

    // Observer pattern: called by the Order (subject) whenever its status changes
    @Override
    public void update(Order order, String message) {
        String note = LocalDateTime.now().format(TIME_FORMAT) + "  " + message;
        notifications.add(0, note); // newest first
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void addOrder(Order order) {
        orderHistory.add(order);
    }

    public List<Order> getOrderHistory() {
        return Collections.unmodifiableList(orderHistory);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public String getNic() {
        return nic;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
