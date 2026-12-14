package freshmart.service;

import freshmart.model.Administrator;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.Product;
import freshmart.model.TimeSlot;
import freshmart.pattern.strategy.PricingStrategyRegistry;
import freshmart.util.BusinessRuleException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Main class the GUI talks to. It creates the managers and loads the sample data.
public class FreshMartSystem {

    private final PricingStrategyRegistry pricing = PricingStrategyRegistry.withDefaultCategories();
    private final InventoryManager inventoryManager = new InventoryManager(pricing);
    private final CustomerManager customerManager = new CustomerManager();
    private final BillingService billingService = new BillingService(pricing);
    private final OrderManager orderManager = new OrderManager(pricing, billingService);
    private final List<Administrator> administrators = new ArrayList<>();

    public InventoryManager inventory() {
        return inventoryManager;
    }

    public CustomerManager customers() {
        return customerManager;
    }

    public OrderManager orders() {
        return orderManager;
    }

    public PricingStrategyRegistry pricing() {
        return pricing;
    }

    public Administrator adminLogin(String username, String password) {
        for (Administrator admin : administrators) {
            if (admin.checkLogin(username, password)) {
                return admin;
            }
        }
        throw new BusinessRuleException("Incorrect username or password.");
    }

    // demo data so the system can be tried straight away
    public void loadSampleData() {
        administrators.add(new Administrator("admin", "admin123", "Kasun Fernando", "admin@freshmart.lk", "0112345678"));

        inventoryManager.addProduct("V001", "Carrots (1kg)", "Vegetables", 450, 120);
        inventoryManager.addProduct("V002", "Leeks (500g)", "Vegetables", 280, 80);
        inventoryManager.addProduct("V003", "Tomatoes (1kg)", "Vegetables", 520, 8);    // low stock
        inventoryManager.addProduct("V004", "Potatoes (1kg)", "Vegetables", 390, 150);
        inventoryManager.addProduct("F001", "Bananas (1kg)", "Fruits", 360, 90);
        inventoryManager.addProduct("F002", "Red Apples (1kg)", "Fruits", 1450, 60);
        inventoryManager.addProduct("F003", "Mangoes (1kg)", "Fruits", 900, 0);         // out of stock
        inventoryManager.addProduct("F004", "Papaya (1 nos)", "Fruits", 480, 40);
        inventoryManager.addProduct("D001", "Fresh Milk (1L)", "Dairy", 590, 100);
        inventoryManager.addProduct("D002", "Cheddar Cheese (200g)", "Dairy", 1850, 35);
        inventoryManager.addProduct("D003", "Set Yoghurt (4 pack)", "Dairy", 480, 6);   // low stock
        inventoryManager.addProduct("D004", "Butter (200g)", "Dairy", 1150, 50);
        inventoryManager.addProduct("H001", "Laundry Powder (1kg)", "Household Essentials", 1250, 70);
        inventoryManager.addProduct("H002", "Dishwash Liquid (500ml)", "Household Essentials", 650, 90);
        inventoryManager.addProduct("H003", "Toilet Paper (10 rolls)", "Household Essentials", 1900, 45);
        inventoryManager.addProduct("H004", "Floor Cleaner (1L)", "Household Essentials", 980, 0); // out of stock

        Customer nimal = customerManager.register("199512345678", "Nimal Perera", "0771234567",
                "45 Galle Road, Colombo 03", "nimal@gmail.com", "nimal123");
        Customer kamala = customerManager.register("856789012V", "Kamala Silva", "0712345678",
                "12 Temple Lane, Kandy", "kamala@yahoo.com", "kamala123");

        // a delivered order and an open order for Nimal, so the history is not empty
        Order delivered = orderManager.placeOrder(nimal, cart("V001", 3, "F002", 2, "D001", 2),
                LocalDate.now().plusDays(1), TimeSlot.MORNING);
        orderManager.moveToNextStatus(delivered.getOrderId());
        orderManager.moveToNextStatus(delivered.getOrderId());
        orderManager.placeOrder(nimal, cart("H001", 4, "H003", 3, "D002", 2),
                LocalDate.now().plusDays(3), TimeSlot.EVENING);
        orderManager.placeOrder(kamala, cart("F001", 5, "F004", 3, "V004", 2),
                LocalDate.now().plusDays(2), TimeSlot.AFTERNOON);
    }

    private Map<Product, Integer> cart(Object... idQuantityPairs) {
        Map<Product, Integer> cart = new LinkedHashMap<>();
        for (int i = 0; i < idQuantityPairs.length; i += 2) {
            cart.put(inventoryManager.getProduct((String) idQuantityPairs[i]), (Integer) idQuantityPairs[i + 1]);
        }
        return cart;
    }
}
