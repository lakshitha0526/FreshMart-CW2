# FreshMart Grocery Delivery System (CI6115 CW2)

A Java 17 desktop application with a Swing GUI. No external libraries are used.
It applies the Builder, Observer, Strategy, State and Decorator design patterns.

## How to run
- IntelliJ IDEA: open this folder, set the project SDK to Java 17, then run the "FreshMart App" run configuration (`freshmart.Main`).
- Terminal: run `./run.sh` from this folder.

## How to run the automated tests
- IntelliJ IDEA: run the "FreshMart Tests" run configuration (`freshmart.FreshMartTests`).
- Terminal: run `./run-tests.sh`. It prints PASS/FAIL for each test (50 tests).

## Demo accounts
| User | Sign in with | Password |
|---|---|---|
| Administrator (click Admin login) | `admin` | `admin123` |
| Customer Nimal Perera | `199512345678` or `nimal@gmail.com` | `nimal123` |
| Customer Kamala Silva | `856789012V` or `kamala@yahoo.com` | `kamala123` |

## Project structure
```
src/freshmart/
  Main.java            starts the program
  model/               Person, Customer, Administrator, Product, Order, OrderItem, Invoice,
                       and the enums StockStatus, TimeSlot
  pattern/builder/     OrderBuilder
  pattern/observer/    OrderObserver
  pattern/state/       OrderState, PlacedState, OutForDeliveryState, DeliveredState, CancelledState
  pattern/strategy/    PricingStrategy, 4 category strategies, PricingStrategyRegistry
  pattern/decorator/   Bill, BillLine, ProductTotalBill, BillDecorator,
                       DiscountDecorator, DeliveryFeeDecorator, TaxDecorator
  service/             FreshMartSystem, InventoryManager, CustomerManager, OrderManager, BillingService
  util/                InputValidator, BusinessRuleException
  gui/                 MainFrame, UserSession, Refreshable, ShopPanel, OrdersPanel, AccountPanel,
                       InventoryPanel, LoginDialog, AdminLoginDialog, RegisterDialog, InvoiceDialog, UiHelper
test/freshmart/
  FreshMartTests.java  automated tests
docs/
  ClassDiagram.puml / .png   class diagram (PlantUML)
  Flowchart.dot / .png       flow chart of the main algorithm (Graphviz)
  screenshots/               screenshots used in the report
```

The assumptions, design, justification and test cases are in the report.
