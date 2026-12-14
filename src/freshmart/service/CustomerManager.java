package freshmart.service;

import freshmart.model.Customer;
import freshmart.util.BusinessRuleException;
import freshmart.util.InputValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Customer registration, sign in and account maintenance.
public class CustomerManager {

    // HashMap keyed by NIC: NIC is unique, so lookups and duplicate checks are O(1)
    private final Map<String, Customer> customersByNic = new HashMap<>();

    public Customer register(String nic, String fullName, String contactNumber, String deliveryAddress,
                             String email, String password) {
        String cleanNic = InputValidator.nic(nic);
        String cleanEmail = InputValidator.email(email);
        if (customersByNic.containsKey(cleanNic)) {
            throw new BusinessRuleException("A customer with NIC " + cleanNic + " is already registered.");
        }
        if (findByEmail(cleanEmail) != null) {
            throw new BusinessRuleException("The email " + cleanEmail + " is already registered.");
        }
        Customer customer = new Customer(cleanNic, InputValidator.required(fullName, "Full name"),
                InputValidator.phone(contactNumber), InputValidator.required(deliveryAddress, "Delivery address"),
                cleanEmail, InputValidator.password(password));
        customersByNic.put(cleanNic, customer);
        return customer;
    }

    // sign in with NIC or email
    public Customer signIn(String nicOrEmail, String password) {
        String key = nicOrEmail == null ? "" : nicOrEmail.trim();
        Customer customer = customersByNic.get(key.toUpperCase());
        if (customer == null) {
            customer = findByEmail(key.toLowerCase());
        }
        if (customer == null || !customer.checkPassword(password)) {
            throw new BusinessRuleException("Incorrect NIC/email or password.");
        }
        return customer;
    }

    // account maintenance: the NIC cannot change, the other details can
    public void updateDetails(Customer customer, String fullName, String contactNumber,
                              String deliveryAddress, String email) {
        String cleanEmail = InputValidator.email(email);
        Customer other = findByEmail(cleanEmail);
        if (other != null && other != customer) {
            throw new BusinessRuleException("The email " + cleanEmail + " is used by another customer.");
        }
        String name = InputValidator.required(fullName, "Full name");
        String phone = InputValidator.phone(contactNumber);
        String address = InputValidator.required(deliveryAddress, "Delivery address");
        customer.setFullName(name);
        customer.setContactNumber(phone);
        customer.setDeliveryAddress(address);
        customer.setEmail(cleanEmail);
    }

    public void changePassword(Customer customer, String currentPassword, String newPassword) {
        if (!customer.checkPassword(currentPassword)) {
            throw new BusinessRuleException("Current password is incorrect.");
        }
        customer.setPassword(InputValidator.password(newPassword));
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customersByNic.values());
    }

    private Customer findByEmail(String email) {
        for (Customer customer : customersByNic.values()) {
            if (customer.getEmail().equalsIgnoreCase(email)) {
                return customer;
            }
        }
        return null;
    }
}
