package freshmart;

import freshmart.model.Customer;
import freshmart.model.Invoice;
import freshmart.model.Order;
import freshmart.model.Product;
import freshmart.model.StockStatus;
import freshmart.model.TimeSlot;
import freshmart.pattern.builder.OrderBuilder;
import freshmart.pattern.strategy.PricingStrategy;
import freshmart.pattern.strategy.PricingStrategyRegistry;
import freshmart.service.FreshMartSystem;
import freshmart.util.BusinessRuleException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

// Automated tests for the business rules, bill calculation and design patterns.
// Plain Java (no test library needed): run with ./run-tests.sh
public class FreshMartTests {

    private static int passed = 0;
    private static int failed = 0;
    private static FreshMartSystem system;
    private static Customer customer;
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);

    public static void main(String[] args) {
        // ---------- administrator ----------
        test("Admin adds a product", () -> {
            Product p = system.inventory().addProduct("V900", "Beans (500g)", "Vegetables", 300, 50);
            check(system.inventory().getProduct("V900") == p, "product stored");
        });
        test("Admin cannot add a duplicate product ID", () -> expectError(() ->
                system.inventory().addProduct("V001", "Copy", "Vegetables", 100, 10), "already exists"));
        test("Admin cannot add a product with price 0", () -> expectError(() ->
                system.inventory().addProduct("V901", "Free", "Vegetables", 0, 10), "more than 0"));
        test("Admin cannot add a product with an unknown category", () -> expectError(() ->
                system.inventory().addProduct("X001", "Bread", "Bakery", 200, 10), "valid category"));
        test("Admin updates product details", () -> {
            system.inventory().updateProduct("V002", "Leeks (1kg)", "Vegetables", 550);
            Product p = system.inventory().getProduct("V002");
            check(p.getName().equals("Leeks (1kg)") && p.getUnitPrice() == 550, "details changed");
        });
        test("Admin removes a product", () -> {
            system.inventory().addProduct("T001", "Temp", "Fruits", 100, 20);
            system.inventory().removeProduct("T001");
            expectError(() -> system.inventory().getProduct("T001"), "No product found");
        });
        test("Stock status follows quantity: 11 = In Stock", () -> {
            system.inventory().updateStockQuantity("V004", 11);
            check(system.inventory().getProduct("V004").getStockStatus() == StockStatus.IN_STOCK, "in stock");
        });
        test("Stock status follows quantity: 10 = Low Stock (boundary)", () -> {
            system.inventory().updateStockQuantity("V004", 10);
            check(system.inventory().getProduct("V004").getStockStatus() == StockStatus.LOW_STOCK, "low stock");
        });
        test("Stock status follows quantity: 0 = Out of Stock", () -> {
            system.inventory().updateStockQuantity("V004", 0);
            check(system.inventory().getProduct("V004").getStockStatus() == StockStatus.OUT_OF_STOCK, "out");
            system.inventory().updateStockQuantity("V004", 150);
        });
        test("Negative stock quantity is rejected", () -> expectError(() ->
                system.inventory().updateStockQuantity("V001", -5), "negative"));
        test("Admin sets stock status by hand", () -> {
            system.inventory().updateStockStatus("V001", StockStatus.OUT_OF_STOCK);
            check(system.inventory().getProduct("V001").getStockStatus() == StockStatus.OUT_OF_STOCK, "manual");
            system.inventory().updateStockQuantity("V001", 120);
        });
        test("View inventory by category returns only that category", () -> {
            for (Product p : system.inventory().getProductsByCategory("Dairy")) {
                check(p.getCategory().equals("Dairy"), "only dairy");
            }
        });

        // ---------- customer ----------
        test("Customer registers with valid details", () -> {
            Customer c = system.customers().register("200012345678", "Ruwan Jayasinghe", "0761234567",
                    "8 Lake Road, Galle", "ruwan@gmail.com", "ruwan123");
            check(c.getNic().equals("200012345678"), "registered");
        });
        test("Registration rejects an invalid NIC", () -> expectError(() -> system.customers().register(
                "12345", "A", "0771111111", "Addr", "a@b.com", "secret1"), "NIC"));
        test("Registration rejects a duplicate NIC", () -> expectError(() -> system.customers().register(
                "199512345678", "A", "0771111111", "Addr", "new@b.com", "secret1"), "already registered"));
        test("Registration rejects a 9-digit contact number", () -> expectError(() -> system.customers().register(
                "991234567V", "A", "077111111", "Addr", "x@b.com", "secret1"), "10 digits"));
        test("Registration rejects an invalid email", () -> expectError(() -> system.customers().register(
                "991234567V", "A", "0771111111", "Addr", "not-an-email", "secret1"), "Email"));
        test("Registration rejects an empty address", () -> expectError(() -> system.customers().register(
                "991234567V", "A", "0771111111", " ", "y@b.com", "secret1"), "address"));
        test("Customer signs in with NIC and with email", () -> {
            check(system.customers().signIn("199512345678", "nimal123") == customer, "nic");
            check(system.customers().signIn("NIMAL@gmail.com", "nimal123") == customer, "email");
        });
        test("Sign in with a wrong password fails", () -> expectError(() ->
                system.customers().signIn("nimal@gmail.com", "wrong"), "Incorrect"));
        test("Customer updates account details", () -> {
            system.customers().updateDetails(customer, "Nimal Perera", "0779999999", "50 Galle Road, Colombo 03", "nimal@gmail.com");
            check(customer.getContactNumber().equals("0779999999"), "updated");
        });
        test("Search by product ID", () -> check(system.inventory().search("d001").size() == 1, "one result"));
        test("Search by part of the name", () -> check(system.inventory().search("milk").size() == 1, "milk"));
        test("Search with no match returns nothing", () -> check(system.inventory().search("pizza").isEmpty(), "empty"));

        // ---------- order rules (Builder) ----------
        test("Order with no products is rejected", () -> expectError(() ->
                place(new LinkedHashMap<>(), TOMORROW, TimeSlot.MORNING), "at least one product"));
        test("Order with a Low Stock product is rejected", () -> expectError(() ->
                place(cart("V003", 1, "V001", 5), TOMORROW, TimeSlot.MORNING), "Only In Stock"));
        test("Order with an Out of Stock product is rejected", () -> expectError(() ->
                place(cart("F003", 1, "F002", 2), TOMORROW, TimeSlot.MORNING), "Only In Stock"));
        test("Same-day delivery is rejected", () -> expectError(() ->
                place(cart("V001", 5), LocalDate.now(), TimeSlot.MORNING), "Same-day"));
        test("Order without a time slot is rejected", () -> expectError(() ->
                place(cart("V001", 5), TOMORROW, null), "time slot"));
        test("Order without a delivery date is rejected", () -> expectError(() ->
                place(cart("V001", 5), null, TimeSlot.MORNING), "delivery date"));
        test("Order below the minimum order value is rejected (Vegetables 2,000)", () -> expectError(() ->
                place(cart("V001", 4), TOMORROW, TimeSlot.MORNING), "minimum order value")); // 1,800
        test("Order exactly at the minimum order value is accepted (boundary)", () -> {
            system.inventory().addProduct("V950", "Pumpkin (1kg)", "Vegetables", 500, 100);
            Order o = place(cart("V950", 4), TOMORROW, TimeSlot.MORNING); // 2,000
            check(o.getStatus().equals("Placed"), "placed");
        });
        test("Quantity more than stock is rejected", () -> expectError(() ->
                place(cart("D002", 500), TOMORROW, TimeSlot.MORNING), "available"));
        test("Builder rejects a customer that is not signed in", () -> expectError(() ->
                new OrderBuilder(system.pricing()).orderId("X").addProduct(system.inventory().getProduct("V001"), 5)
                        .deliveryDate(TOMORROW).timeSlot(TimeSlot.MORNING).build(), "sign in"));
        test("Placing an order reduces stock", () -> {
            int before = system.inventory().getProduct("H002").getStockQuantity();
            place(cart("H002", 7), TOMORROW, TimeSlot.EVENING);
            check(system.inventory().getProduct("H002").getStockQuantity() == before - 7, "stock reduced");
        });

        // ---------- bill (Strategy + Decorator) ----------
        test("Bill without discount: 5 x 450 Vegetables", () -> {
            Invoice inv = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING).getInvoice();
            // 2,250 - 0 + 300 + 5% of 2,250 (112.50) = 2,662.50
            checkMoney(inv.getProductTotal(), 2250);
            checkMoney(inv.getDiscount(), 0);
            checkMoney(inv.getDeliveryFee(), 300);
            checkMoney(inv.getTax(), 112.50);
            checkMoney(inv.getFinalAmount(), 2662.50);
        });
        test("Product total exactly 10,000 gets no discount (boundary)", () -> {
            system.inventory().addProduct("H950", "Rice Cooker Cleaner", "Household Essentials", 1000, 100);
            Invoice inv = place(cart("H950", 10), TOMORROW, TimeSlot.MORNING).getInvoice();
            checkMoney(inv.getDiscount(), 0);
            checkMoney(inv.getFinalAmount(), 10000 + 500 + 1000); // 11,500
        });
        test("Product total over 10,000 gets the category discount", () -> {
            system.inventory().addProduct("H950", "Rice Cooker Cleaner", "Household Essentials", 1000, 100);
            Invoice inv = place(cart("H950", 11), TOMORROW, TimeSlot.MORNING).getInvoice();
            // 11,000 - 1,100 + 500 + 10% of 9,900 (990) = 11,390
            checkMoney(inv.getDiscount(), 1100);
            checkMoney(inv.getTax(), 990);
            checkMoney(inv.getFinalAmount(), 11390);
        });
        test("Mixed categories: each category rate and highest delivery fee", () -> {
            // Fruits 8 x 1,450 = 11,600 ; Dairy 2 x 590 = 1,180 ; total 12,780 (> 10,000)
            Invoice inv = place(cart("F002", 8, "D001", 2), TOMORROW, TimeSlot.AFTERNOON).getInvoice();
            checkMoney(inv.getProductTotal(), 12780);
            checkMoney(inv.getDiscount(), 580 + 94.40);                 // 5% + 8%
            checkMoney(inv.getDeliveryFee(), 400);                      // Dairy fee is highest
            checkMoney(inv.getTax(), 11020 * 0.05 + 1085.60 * 0.08);    // 551 + 86.848
            checkMoney(inv.getFinalAmount(), 12780 - 674.40 + 400 + 637.848);
        });
        test("Strategy: a new category is added without changing billing code", () -> {
            system.pricing().register(new PricingStrategy() {
                public String getCategoryName() { return "Bakery"; }
                public double getDeliveryFee() { return 250; }
                public double getMinimumOrderValue() { return 1000; }
                public double getDiscountRate() { return 0.03; }
                public double getTaxRate() { return 0.02; }
            });
            system.inventory().addProduct("B001", "Bread", "Bakery", 250, 100);
            Invoice inv = place(cart("B001", 4), TOMORROW, TimeSlot.MORNING).getInvoice();
            checkMoney(inv.getFinalAmount(), 1000 + 250 + 20);
        });
        test("Registry rejects an unknown category", () -> expectError(() ->
                PricingStrategyRegistry.withDefaultCategories().getStrategy("Meat"), "Unknown"));

        // ---------- lifecycle (State + Observer) ----------
        test("New order starts as Placed and customer is notified", () -> {
            int before = customer.getNotifications().size();
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            check(o.getStatus().equals("Placed"), "placed");
            check(customer.getNotifications().size() == before + 1, "notified");
        });
        test("Placed -> Out for Delivery -> Delivered, each change notifies", () -> {
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            int before = customer.getNotifications().size();
            system.orders().moveToNextStatus(o.getOrderId());
            check(o.getStatus().equals("Out for Delivery"), "out for delivery");
            system.orders().moveToNextStatus(o.getOrderId());
            check(o.getStatus().equals("Delivered"), "delivered");
            check(customer.getNotifications().size() == before + 2, "two notifications");
            check(customer.getNotifications().get(0).contains("Delivered"), "latest says delivered");
        });
        test("Delivered order cannot move further", () -> {
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            system.orders().moveToNextStatus(o.getOrderId());
            system.orders().moveToNextStatus(o.getOrderId());
            expectError(() -> system.orders().moveToNextStatus(o.getOrderId()), "already been delivered");
        });
        test("Placed order can be cancelled and stock is returned", () -> {
            int before = system.inventory().getProduct("V001").getStockQuantity();
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            system.orders().cancelOrder(customer, o.getOrderId());
            check(o.getStatus().equals("Cancelled"), "cancelled");
            check(system.inventory().getProduct("V001").getStockQuantity() == before, "stock back");
            check(customer.getNotifications().get(0).contains("Cancelled"), "cancel notified");
        });
        test("Out for Delivery order cannot be cancelled", () -> {
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            system.orders().moveToNextStatus(o.getOrderId());
            expectError(() -> system.orders().cancelOrder(customer, o.getOrderId()), "Out for Delivery");
            check(o.getStatus().equals("Out for Delivery"), "status unchanged");
        });
        test("Cancelled order cannot be cancelled again or delivered", () -> {
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            system.orders().cancelOrder(customer, o.getOrderId());
            expectError(() -> system.orders().cancelOrder(customer, o.getOrderId()), "already cancelled");
            expectError(() -> system.orders().moveToNextStatus(o.getOrderId()), "cancelled");
        });
        test("Customer cannot cancel another customer's order", () -> {
            Customer kamala = system.customers().signIn("kamala@yahoo.com", "kamala123");
            Order o = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            expectError(() -> system.orders().cancelOrder(kamala, o.getOrderId()), "your own");
        });
        test("Order history lists the customer's orders", () -> {
            int before = customer.getOrderHistory().size();
            place(cart("V001", 5), TOMORROW, TimeSlot.MORNING);
            check(customer.getOrderHistory().size() == before + 1, "history grows");
        });
        test("Invoice shows customer, products and every bill step", () -> {
            String text = place(cart("V001", 5), TOMORROW, TimeSlot.MORNING).getInvoice().toText();
            for (String part : new String[]{"Nimal Perera", "199512345678", "V001", "Carrots", "Vegetables",
                    "Product total", "discount", "delivery fee", "tax", "FINAL PAYABLE AMOUNT"}) {
                check(text.contains(part), "invoice contains " + part);
            }
        });

        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed, " + (passed + failed) + " total");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- helpers ----------

    private interface TestBody {
        void run();
    }

    // each test gets fresh sample data so tests do not affect each other
    private static void test(String name, TestBody body) {
        system = new FreshMartSystem();
        system.loadSampleData();
        customer = system.customers().signIn("nimal@gmail.com", "nimal123");
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + t.getMessage());
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("check failed: " + what);
        }
    }

    private static void checkMoney(double actual, double expected) {
        if (Math.abs(actual - expected) > 0.005) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void expectError(Runnable action, String messagePart) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            if (!e.getMessage().toLowerCase().contains(messagePart.toLowerCase())) {
                throw new AssertionError("wrong message: " + e.getMessage());
            }
            return;
        }
        throw new AssertionError("expected an error containing '" + messagePart + "'");
    }

    private static Order place(Map<Product, Integer> cart, LocalDate date, TimeSlot slot) {
        return system.orders().placeOrder(customer, cart, date, slot);
    }

    private static Map<Product, Integer> cart(Object... idQuantityPairs) {
        Map<Product, Integer> cart = new LinkedHashMap<>();
        for (int i = 0; i < idQuantityPairs.length; i += 2) {
            cart.put(system.inventory().getProduct((String) idQuantityPairs[i]), (Integer) idQuantityPairs[i + 1]);
        }
        return cart;
    }
}
