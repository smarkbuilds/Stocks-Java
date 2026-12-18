# Viva Preparation & Technical Design Guide

**Project:** Stock Market Paper Trading & Portfolio Tracker  
**Language:** Core Java (Standard JDK, zero external dependencies)

---

## Part 1: 14-Point Technical Deep Dive (Grounded in Actual Source Code)

### 1. Project Architecture
The codebase uses a modular, layered package structure in pure Java:
- **Entry / Presentation Layer (`Main.java`)**: Menu-driven CLI (`0–14`), demo data seeding (`seedInitialDemoData()`), background market thread startup/shutdown, and centralized multi-catch error handling.
- **Domain Model Layer (`model/`)**: `User` (abstract), `Investor`, `Admin`, `Wallet`, `Stock`, `Holding`, `Portfolio`, `Order`, `Trade`, `Transaction`.
- **Enum Layer (`enums/`)**: `OrderStatus`, `OrderType`, `TransactionType`, `UserType`.
- **Exception Layer (`exception/`)**: `InsufficientFundsException`, `InsufficientStocksException`, `InvalidOrderException`, `StockNotFoundException`, `UserNotFoundException`.
- **Service Layer (`services/`)**: `UserService`, `StockService`, `TransactionService`, `PortfolioService`, `TradingService`, `MarketPriceSimulator`.
- **Utility Layer (`util/`)**: `IdGenerator`, `DateUtil`, `InputValidator`, `FileManager`.
- **Test Layer (`test/`)**: `ProjectTestRunner`.

---

### 2. OOP Principles Used (With Actual Code Examples)
1. **Abstraction**:
   - `model/User.java` is an `abstract class` defining common identity fields (`userId`, `name`, `email`, `userType`) and declaring `public abstract void displayProfile();`.
2. **Inheritance**:
   - `Investor extends User` (`model/Investor.java`) adds `Wallet` and `Portfolio` via composition.
   - `Admin extends User` (`model/Admin.java`) adds `department`.
3. **Polymorphism**:
   - **Runtime (Method Overriding)**: `Investor` and `Admin` both override `User.displayProfile()`.
   - **Compile-time (Overloading)**: `Wallet()` vs `Wallet(BigDecimal)` and `Stock(symbol, name, price)` vs `Stock(symbol, name, exchange, price, previousClose)`.
4. **Encapsulation**:
   - `Wallet.balance`, `Holding.quantity`, `Holding.averagePrice`, `Portfolio.holdings`, and `Order.remainingQuantity` are `private` and can only be modified through validated methods (`deposit`, `withdraw`, `addShares`, `reduceShares`, `fill`, `cancel`).

---

### 3. Collections Used and Why They Were Selected
- **`HashMap<String, Investor>` (`UserService`)**, **`HashMap<String, Stock>` (`StockService`)**, **`HashMap<String, Holding>` (`Portfolio`)**: Selected for **O(1)** average-time lookups by unique key (`investorId` or stock `symbol`).
- **`HashMap<String, PriorityQueue<Order>>` (`TradingService`)**: Separates buy and sell order books cleanly per stock symbol (`RELIANCE`, `TCS`, etc.).
- **`PriorityQueue<Order>` (`TradingService`)**: Selected because an exchange order book must always surface the **highest bid** (buy) and **lowest ask** (sell) at the head (`peek()`) in **O(1)** and insert/remove in **O(log n)**, rather than re-sorting a list on every order.
- **`ArrayList<Order>`, `ArrayList<Trade>`, `ArrayList<Transaction>` (`TradingService`, `TransactionService`)**: Selected to preserve chronological insertion order and fast indexed/sequential iteration for audit histories.
- **`Collections.unmodifiableList` / `Collections.unmodifiableCollection`**: Returned by getters (`UserService.getAllInvestors()`, `StockService.getAllStocks()`, `Portfolio.getAllHoldings()`, `TradingService.getAllOrders()`, `TransactionService.getAllTransactions()`) to prevent callers from mutating internal service collections.

---

### 4. Multithreading and Concurrency
The project demonstrates genuine Java multithreading in two places, protected by `synchronized` critical sections:
1. **Background Daemon Thread (`services/MarketPriceSimulator.java`)**:
   - Implements `Runnable` and runs on `marketThread` (`setDaemon(true)`) started in `Main.main()`.
   - Uses a `volatile boolean running` flag, `Thread.sleep(5000)`, and `InterruptedException` handling to update stock prices safely every 5 seconds in the background while the user interacts with the menu.
   - Cleanly stopped (`marketSimulator.stop(); marketThread.interrupt();`) on exit.
2. **Concurrent Order Simulation (`Main.handleConcurrentTradingDemo()`, Menu Option `14`)**:
   - Spawns `Buyer-Thread` and `Seller-Thread` simultaneously (`start()` + `join()`), placing 5 concurrent `BUY` and 5 concurrent `SELL` limit orders on `SBIN` through `TradingService.placeOrder()`.
3. **Thread-Safe Shared State (`synchronized`)**:
   - `IdGenerator`: `nextInvestorId()`, `nextOrderId()`, `nextTradeId()`, `nextTransactionId()` prevent duplicate IDs under concurrent calls.
   - `Wallet`, `Stock`, `Holding`, `Portfolio`: Protect cash balances, stock prices (`price` + `previousClose`), and holdings from race conditions.
   - `TradingService`: `placeOrder()`, `matchOrders()`, `cancelOrder()`, `depositFunds()`, `withdrawFunds()`, `displayOrderBook()`, and `displayCompletedTrades()` are `synchronized` so concurrent threads cannot corrupt order queues or balances.

---

### 5. File Handling (And Why No JDBC)
- **No JDBC/Database**: Trading state is intentionally kept **in-memory** in Java Collections for fast simulation with zero external DB setup.
- **File Handling (`util/FileManager.java`)**:
  - `exportPortfolioReport(Collection<Investor> investors, String filePath)` writes a UTF-8 formatted audit report (`portfolio_audit_report.txt`).
  - Uses **`try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8))`** (**try-with-resources**) so the file handle is always closed cleanly even if writing throws an `IOException`.
  - Uses `StringBuilder` for efficient header construction and `Iterator` to traverse investors and holdings.

---

### 6. Lambda Expressions and Stream API
Implemented in actual production methods:
- **`PortfolioService.displayAnalytics()`**:
  - `holdings.stream().filter(h -> h.getProfitLoss().compareTo(BigDecimal.ZERO) > 0).count()` (and `< 0`, `== 0`) for position breakdown.
  - `holdings.stream().max(Comparator.comparing(Holding::getProfitLoss))` and `.min(...)` for top and weakest performers.
  - `holdings.stream().max(Comparator.comparing(Holding::getCurrentValue))` for largest holding.
  - `holdings.stream().sorted((h1, h2) -> h2.getCurrentValue().compareTo(h1.getCurrentValue())).collect(Collectors.toList())` for asset allocation weights.
- **`Portfolio`**:
  - `getTotalInvestedValue()` and `getTotalCurrentValue()` use `holdings.values().stream().map(...).reduce(BigDecimal.ZERO, BigDecimal::add)`.
- **`TradingService`**:
  - `BUY_ORDER_COMPARATOR` and `SELL_ORDER_COMPARATOR` use lambda expressions.
  - `displayOrderBook()` uses `stream().sorted(...).collect(Collectors.toList())`.
- **`TransactionService`**:
  - `getTransactionsByInvestor()` uses `stream().filter(...).collect(Collectors.toList())`.
- **`Main.handleViewStocks()`**:
  - Uses `stockService.getAllStocks().stream().sorted(Comparator.comparing(Stock::getSymbol))`.

---

### 7. Exception Handling
- **Custom Unchecked Exceptions** (`extends RuntimeException`, each with `serialVersionUID = 1L`):
  1. `UserNotFoundException`: Missing or empty investor ID (`UserService.getInvestor`).
  2. `StockNotFoundException`: Unknown or empty stock symbol (`StockService.getStock`).
  3. `InsufficientFundsException`: Withdrawal or buy order exceeds available cash (`Wallet.withdraw`, `TradingService.withdrawFunds`, `TradingService.placeOrder`).
  4. `InsufficientStocksException`: Sell order or share removal exceeds available shares (`Portfolio.removeStock`, `TradingService.placeOrder`).
  5. `InvalidOrderException`: Invalid order inputs, illegal fill quantity, or invalid/unauthorized cancellation (`Order`, `TradingService`).
- **Centralized Multi-Catch (`Main.java`)**:
  - Catches all 5 custom exceptions plus `IllegalArgumentException` in one multi-catch block, displays `[ERROR] <message>`, and keeps the menu loop running.
  - Catches `IllegalStateException` if `stdin` closes (EOF) and exits gracefully.
- **Resource Cleanup (`FileManager.java`)**: `try-with-resources` closes `BufferedWriter` automatically, propagating `IOException` to `Main.handleExportReport()`.

---

### 8. Input Validation
Handled at **two levels** (defensive UI + defensive domain/service):
1. **Console Level (`util/InputValidator.java`)**:
   - `readInt(scanner, prompt, min, max)`: Loops until a valid integer within `[min, max]` is entered; catches `NumberFormatException`.
   - `readBigDecimal(scanner, prompt, min)`: Loops until a valid decimal `>= min` is entered; catches `NumberFormatException`.
   - `readNonEmptyString(scanner, prompt)`: Rejects blank/whitespace-only inputs.
   - `readValidEmail(scanner, prompt)`: Checks `isValidEmail()` (no spaces, single `@`, `.` after `@`, non-empty local/domain parts).
   - Checks `scanner.hasNextLine()` to avoid `NoSuchElementException` on EOF.
2. **Domain/Service Level**:
   - `UserService`, `StockService`, `Wallet`, `Holding`, `Order`, `TradingService`, `TransactionService`, and `FileManager` all validate arguments directly so invalid calls from tests or other callers cannot corrupt state.

---

### 9. Important Classes & Responsibilities

| Class | Core Responsibility |
|---|---|
| `Main` | CLI menu loop (`0–14`), demo seeding, user interaction, multi-catch handler |
| `TradingService` | Order books (`PriorityQueue`), soft reservations, price-time matching, self-trade prevention, cash deposit/withdraw coordination |
| `Portfolio` | `HashMap<String, Holding>` position management and Stream-based total valuation |
| `Holding` | Tracks shares owned and recomputes weighted average buy price on accumulation |
| `Order` | Limit order state machine (`PENDING` -> `PARTIALLY_FILLED` -> `COMPLETED` / `CANCELLED`) + `Comparable<Order>` |
| `Wallet` | Validated, `BigDecimal`-backed virtual INR cash balance |
| `PortfolioService` | Console portfolio table (`Iterator`) and Stream-based analytics |
| `FileManager` | UTF-8 audit report writer using `try-with-resources` and `StringBuilder` |
| `ProjectTestRunner` | Automated 13-case unit & integration test runner |

---

### 10. Data Flow Between Modules
`Main` -> validates input via `InputValidator` -> delegates to `UserService` / `StockService` / `TradingService` -> `TradingService` checks `Wallet` & `Portfolio` soft reservations, updates `Order` queues, executes `matchOrders()` -> updates buyer/seller `Wallet` and `Portfolio`, updates `Stock` LTP via `StockService`, records `Trade`, and logs `BUY`/`SELL` in `TransactionService` -> `PortfolioService` and `FileManager` read `Investor`/`Portfolio`/`Wallet` to render console analytics or write `portfolio_audit_report.txt`.

---

### 11. Important Design Decisions
1. **`BigDecimal` over `double`**: Avoids IEEE 754 binary floating-point rounding drift in currency and P&L calculations.
2. **Soft Reservations over Premature Balance Deduction**: Keeps cash in `Wallet` and shares in `Portfolio` until actual trade execution, while computing `availableCash = balance - pendingBuyAmount` and `availableShares = owned - pendingSellQty`. Cancelling an order requires zero refund accounting—its exclusion from `isOpen()` immediately frees the reservation.
3. **Resting Seller Price Policy**: When `buyPrice >= sellPrice`, trade executes at `sellOrder.getPrice()`, matching standard resting-limit execution so the buyer never pays more than their bid and the seller gets at least their ask.
4. **Deterministic `orderId` Tie-Breaker in `Order.compareTo()`**: Breaks same-millisecond `LocalDateTime.now()` ties using `orderId` so FIFO order priority stays consistent.
5. **Plain ASCII `Rs.` instead of `₹` in console/file output**: Prevents `?` mojibake on Windows PowerShell/CMD default codepages (Cp437/Cp1252).

---

### 12. Challenges Faced & How They Were Resolved
1. **Withdrawal Breaking Soft Reservations**: Originally `Main` called `Wallet.withdraw()` directly, allowing an investor to withdraw cash already committed to open `BUY` orders. **Fix**: Moved withdrawal through `TradingService.withdrawFunds()`, which checks `wallet.balance - pendingBuyAmount`.
2. **Same-Tick Timestamp Ties in `PriorityQueue` & Self-Trade Prevention**: Fast sequential orders could share identical `LocalDateTime.now()` values. **Fix**: Updated `Order.compareTo()` to fall back to `this.orderId.compareTo(other.orderId)` when timestamps match.
3. **Console Currency Encoding on Windows**: `₹` printed as `?` on Windows PowerShell. **Fix**: Standardized output formatting to `Rs.` and explicitly used UTF-8 in `FileManager`.
4. **Unchecked Lookup Gaps**: `handleViewTransactionHistory` and `handleViewOrders` didn't verify investor existence, and `StockService.getStock` didn't guard against `null`/whitespace. **Fix**: Added upfront `userService.getInvestor(id)` checks and null/trim guards in `StockService`.

---

### 13. Testing Approach
- Built [`test/ProjectTestRunner.java`](test/ProjectTestRunner.java) using pure standard Java (no external JUnit dependency needed).
- Tests cover **14 scenarios** across normal inputs, invalid inputs, empty inputs, boundary conditions, and multithreaded concurrency (4 worker threads + `MarketPriceSimulator` daemon thread).
- Complemented with full end-to-end piped CLI runs of `Main` across options `0–14`.

---

### 14. Limitations & Future Improvements
- **Limitations**: In-memory only (state resets on exit), limit orders only (no market/stop-loss), no live external price feed, console UI.
- **Future Work**: JDBC/SQLite persistence, market/stop-loss orders, admin stock price simulation menu, CSV/JSON state export/import.

---

## Part 2: 26 Viva Questions & Answers (Based on Actual Source Code)

**Q1. Why did you choose `BigDecimal` instead of `double` for prices and balances?**  
**A:** `double` uses IEEE 754 binary floating-point, where values like `0.1 + 0.2` cause precision errors. In `Wallet`, `Stock`, `Holding`, `Order`, `Trade`, and `TradingService`, we use `BigDecimal` with `RoundingMode.HALF_UP` (scale 2 for currency, scale 4 for weighted average cost in `Holding`) so balances and P&L never drift.

**Q2. How does your order matching engine in `TradingService` enforce Price-Time Priority?**  
**A:** `TradingService` stores per-symbol `PriorityQueue<Order>` books using `BUY_ORDER_COMPARATOR` (highest `price` first, then `o1.compareTo(o2)`) and `SELL_ORDER_COMPARATOR` (lowest `price` first, then `o1.compareTo(o2)`). `Order.compareTo()` compares `createdAt` and breaks same-tick ties using `orderId`.

**Q3. At what price does a matched trade execute when `buyPrice > sellPrice`?**  
**A:** In `TradingService.matchOrders()`, `BigDecimal tradePrice = sellOrder.getPrice();`—it executes at the resting seller's limit price, ensuring the buyer pays at most their limit bid and the seller receives their ask price.

**Q4. Explain "Soft Reservations" and where they are implemented.**  
**A:** Instead of deducting cash or shares when an order is placed, `TradingService.placeOrder()` calls `getPendingBuyAmount(investorId)` (for `BUY`) and `getPendingSellQuantity(investorId, symbol)` (for `SELL`) across `isOpen()` orders. Available cash is `wallet.getBalance() - pendingBuyAmount`, and available shares are `ownedQty - pendingSellQty`. `TradingService.withdrawFunds()` also checks `availableCash` so locked funds cannot be withdrawn.

**Q5. What happens when an investor cancels an open order?**  
**A:** `TradingService.cancelOrder(investorId, orderId)` verifies investor existence, finds the matching order, checks `targetOrder.isOpen()`, calls `targetOrder.cancel()` (setting `OrderStatus.CANCELLED`), and removes it from the stock's `PriorityQueue`. Because `getPendingBuyAmount()` and `getPendingSellQuantity()` filter on `o.isOpen()`, reserved cash or shares are released automatically.

**Q6. How does your system prevent Self-Trades?**  
**A:** Inside `TradingService.matchOrders()`, before settling a trade, it checks `buyOrder.getInvestorId().equalsIgnoreCase(sellOrder.getInvestorId())`. If both top orders belong to the same investor, it compares `sellOrder.compareTo(buyOrder) > 0`, cancels the newer order, and polls it out of its queue.

**Q7. How is a partial order fill handled in `Order` and `TradingService`?**  
**A:** `matchQuantity = Math.min(buyOrder.getRemainingQuantity(), sellOrder.getRemainingQuantity())`. Both orders call `order.fill(matchQuantity)`. In `Order.fill()`, if `remainingQuantity > 0`, status becomes `OrderStatus.PARTIALLY_FILLED` and the order stays in the `PriorityQueue`; when `remainingQuantity == 0`, status becomes `OrderStatus.COMPLETED` and `matchOrders()` polls it from the queue.

**Q8. How does `Holding.addShares()` calculate the average buy price?**  
**A:** It computes a weighted average: `(averagePrice * quantity + buyPrice * additionalQuantity) / (quantity + additionalQuantity)` using `BigDecimal.divide(..., 4, RoundingMode.HALF_UP)`.

**Q9. What happens when an investor sells all shares of a stock in `Portfolio`?**  
**A:** `Portfolio.removeStock()` calls `h.reduceShares(quantity)`. When `h.getQuantity() == 0`, it removes the symbol entry from the `HashMap<String, Holding>` (`holdings.remove(sym)`).

**Q10. How is OOP Abstraction and Polymorphism demonstrated in your code?**  
**A:** `User` is an `abstract class` with `abstract void displayProfile()`. Both `Investor` and `Admin` extend `User` and override `displayProfile()`, so any `User` reference can call `displayProfile()` polymorphically.

**Q11. Why did you choose Composition (`Investor` has-a `Wallet` and `Portfolio`) instead of Inheritance?**  
**A:** An investor *is a* `User` (inheritance), but an investor *has a* `Wallet` and *has a* `Portfolio` (composition). Composition keeps cash management (`Wallet`) and stock position management (`Portfolio`) modular and independently testable.

**Q12. Why did you use `HashMap` in `UserService`, `StockService`, and `Portfolio`?**  
**A:** Each stores entities keyed by a unique identifier (`investorId` or stock `symbol`). `HashMap` gives O(1) average lookup time instead of O(n) linear scanning.

**Q13. Why do `UserService.getAllInvestors()` and `Portfolio.getAllHoldings()` return `Collections.unmodifiableCollection(...)`?**  
**A:** To preserve encapsulation. External callers (like `Main` or `PortfolioService`) can iterate over the items for display or reporting without being able to add/remove elements from the internal map or list directly.

**Q14. Where do you use Java Stream API and Lambda Expressions?**  
**A:**
- `PortfolioService.displayAnalytics()`: `filter`, `count`, `max`, `min`, `sorted`, `collect`.
- `Portfolio.getTotalInvestedValue()` & `getTotalCurrentValue()`: `stream().map(...).reduce(BigDecimal.ZERO, BigDecimal::add)`.
- `TradingService`: lambda comparators (`BUY_ORDER_COMPARATOR`, `SELL_ORDER_COMPARATOR`) and `displayOrderBook()` sorting.
- `TransactionService.getTransactionsByInvestor()`: `stream().filter(...).collect(Collectors.toList())`.
- `Main.handleViewStocks()`: `stream().sorted(Comparator.comparing(Stock::getSymbol))`.

**Q15. Where do you still use `Iterator` and why?**  
**A:** `Iterator` is used in `PortfolioService.displayPortfolio()`, `TransactionService.displayInvestorTransactions()`, `FileManager.exportPortfolioReport()`, and `Main` (`handleViewStocks`, `handleViewOrders`, `selectInvestorId`) to demonstrate standard collection traversal without exposing the underlying `HashMap` or `List` structure.

**Q16. Why did you extend `RuntimeException` for your 5 custom exceptions?**  
**A:** Extending `RuntimeException` makes them unchecked domain exceptions (`UserNotFoundException`, `StockNotFoundException`, `InsufficientFundsException`, `InsufficientStocksException`, `InvalidOrderException`). Services can throw them cleanly without cluttering every intermediate method signature with `throws`, while `Main` catches all of them cleanly in one multi-catch block.

**Q17. How does `FileManager` guarantee safe resource cleanup?**  
**A:** `FileManager.exportPortfolioReport()` opens `BufferedWriter` via `Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)` inside a **try-with-resources** statement, which automatically closes the stream whether execution succeeds or throws an `IOException`.

**Q18. Why did you choose `StringBuilder` inside `FileManager`?**  
**A:** `String` is immutable in Java, so repeated `+` concatenation creates intermediate `String` objects. `StringBuilder` builds the report header in a mutable buffer before writing to `BufferedWriter`.

**Q19. How does `InputValidator` prevent crashes on invalid console inputs?**  
**A:** `readInt` and `readBigDecimal` loop with `try-catch (NumberFormatException)` and range checks. `readNonEmptyString` rejects blank lines, `readValidEmail` validates email format, and `scanner.hasNextLine()` checks prevent `NoSuchElementException` on EOF.

**Q20. How does multithreading work in your project and why are methods marked `synchronized`?**  
**A:** `MarketPriceSimulator` (`implements Runnable`) runs on a background daemon `Thread` updating `Stock` prices every 5 seconds, and Menu Option `14` (`handleConcurrentTradingDemo()`) runs `Buyer-Thread` and `Seller-Thread` concurrently with `start()` and `join()`. Shared methods in `Wallet`, `Stock`, `Portfolio`, `IdGenerator`, and `TradingService` are marked `synchronized` to prevent race conditions and lost updates when multiple threads access balances, stock prices, or order queues at the same time.

**Q21. Why does `Stock.setPrice()` also update `previousClose`?**  
**A:** Whenever a trade executes, `TradingService.matchOrders()` calls `stockService.updateStockPrice(symbol, tradePrice)`. `Stock.setPrice()` moves the prior price into `previousClose` and sets the new LTP so `getChangeAmount()` and `getChangePercentage()` dynamically reflect the latest price movement.

**Q22. How does `Order` implement `Comparable<Order>` and why is that useful?**  
**A:** `Order implements Comparable<Order>` compares `createdAt` and falls back to `orderId`. This gives `Order` a natural chronological ordering, which `BUY_ORDER_COMPARATOR` and `SELL_ORDER_COMPARATOR` reuse (`o1.compareTo(o2)`) to break price ties fairly (FIFO).

**Q23. What happens if `Main.handleDepositFunds()` or `handleWithdrawFunds()` receives an unknown Investor ID?**  
**A:** `Main` immediately calls `userService.getInvestor(id)`, which throws `UserNotFoundException`. The multi-catch block in `Main.main()` catches it, prints `[ERROR] Investor with ID '...' was not found.`, and returns cleanly to the main menu.

**Q24. How is `Portfolio` Net Worth calculated?**  
**A:** In `PortfolioService.displayPortfolio()` and `FileManager.exportPortfolioReport()`, `netWorth = investor.getWallet().getBalance().add(investor.getPortfolio().getTotalCurrentValue())`, combining liquid cash and current market value of all equity holdings.

**Q25. Why did you write `ProjectTestRunner` instead of using JUnit?**  
**A:** To keep the project 100% dependency-free and compilable/runnable on any machine with just `javac` and `java`, while still automating verification of normal, invalid, empty, and edge-case behaviors across 13 test cases.

**Q26. What happens if an investor tries to cancel someone else's order or an already completed order?**  
**A:** `TradingService.cancelOrder()` filters by both `orderId` and `investorId`. If not found for that investor, it throws `InvalidOrderException("Order not found or unauthorized...")`. If found but `!targetOrder.isOpen()`, it throws `InvalidOrderException("Order ... is already COMPLETED/CANCELLED")`.

---

## Part 3: Communication & Evaluation Presentation Script

### 1. 30-Second Project Introduction
> "My project is a **Stock Market Paper Trading & Portfolio Tracker** built in Core Java. It simulates an NSE/BSE-style limit-order exchange in memory where multiple investors can manage virtual INR wallets, place BUY and SELL limit orders, and track real-time portfolio valuations. Behind the scenes, it uses a `PriorityQueue` matching engine with Price-Time Priority, soft cash/share reservations, `BigDecimal` financial precision, Java Stream API analytics, and UTF-8 audit report export."

### 2. 2-Minute Project Explanation
> "To understand how real exchanges match buyers and sellers without financial inconsistencies, I built this console application in Core Java using a layered architecture across `model`, `services`, `enums`, `exception`, and `util` packages.
>
> At startup, `Main` seeds two sample investors (`INV101` Rahul and `INV102` Priya) and seven Indian stocks (`RELIANCE`, `TCS`, `INFY`, `HDFCBANK`, `ITC`, `TATAMOTORS`, `SBIN`). Each `Investor` extends an abstract `User` class—demonstrating inheritance and polymorphism alongside `Admin`—and composes a `Wallet` and a `Portfolio`.
>
> When an investor places a limit order through `TradingService`, the engine first validates **soft reservations** so they cannot double-spend cash committed to open BUY orders (including on withdrawals) or oversell shares committed to open SELL orders. Valid orders enter per-stock `PriorityQueue` books sorted by highest bid / lowest ask and FIFO sequence. Whenever `Buy Price >= Sell Price` for two different investors, `matchOrders()` executes full or partial fills at the resting seller's price, transfers cash and shares atomically, logs `Trade` and `Transaction` records, and updates the stock's Last Traded Price.
>
> Finally, `PortfolioService` uses `Iterator` and the Java Stream API (`filter`, `max`, `min`, `sorted`, `map`, `reduce`) to show unrealized P&L and asset allocation weights, `FileManager` exports an audit report using `try-with-resources`, and `ProjectTestRunner` verifies 13 automated test cases."

### 3. Complete End-to-End Workflow (for Live Demo)
1. **Start app**: `java -cp bin Main` -> Show clean main menu (`0–14`) with background `MarketPriceSimulator` running.
2. **Option 2 (Stock Catalog)**: Show 7 stocks sorted alphabetically with prices and change %.
3. **Option 1 (Register Investor)**: Show email validation rejecting invalid format, then registering `INV103` with `Rs.100000.00`.
4. **Option 5 (BUY Order)**: Place BUY for `INV101` on `INFY`, Qty `10`, Price `1520` -> Status `PENDING`.
5. **Option 11 (Order Book)**: Inspect `INFY` order book showing `ORD501` resting on the BUY side.
6. **Option 6 (SELL Order)**: Place SELL for `INV102` on `INFY`, Qty `6`, Price `1500` -> Partial fill! `ORD502` `COMPLETED`, `ORD501` `PARTIALLY_FILLED` (4 remaining).
7. **Option 12 (Completed Trades) & Option 11 (Order Book)**: Show `TRD1001` executed at `Rs.1500.00` and remaining 4 shares on `INFY` buy book.
8. **Option 10 (Cancel Order)**: Cancel `INV101`'s remaining `ORD501` -> soft-reserved cash released.
9. **Option 7 (Portfolio & Analytics)**: Inspect `INV101` portfolio and run Stream analytics (`y`).
10. **Option 8 (Transactions)**: Show the complete `DEPOSIT`, `WITHDRAW`, `BUY`, and `SELL` audit log.
11. **Option 14 (Multi-Threaded Demo) & Option 13 (Export Report)**: Run concurrent `Buyer-Thread` & `Seller-Thread` (`Option 14`) and generate `portfolio_audit_report.txt` (`Option 13`) via `try-with-resources`.
12. **Error Handling Check**: Enter an invalid menu choice or unknown investor ID `INV999` to show graceful recovery without crashing.

### 4. Key Methods to Know Cold
- `TradingService.placeOrder()` — validates inputs, enforces soft reservations, queues order, invokes `matchOrders()`.
- `TradingService.matchOrders()` — matches crossing orders in `PriorityQueue`, prevents self-trades, settles cash/shares, updates LTP.
- `TradingService.withdrawFunds()` — prevents withdrawing cash locked in open `BUY` orders.
- `Holding.addShares()` — recalculates weighted-average buy price with `BigDecimal`.
- `PortfolioService.displayAnalytics()` — computes P&L breakdown and sorted allocation weights with Streams.
- `FileManager.exportPortfolioReport()` — writes formatted UTF-8 report with `try-with-resources`.

### 5. Questions About Individual Contribution
- *"What was your specific role / hardest part you built?"*  
  Explain implementing `TradingService.matchOrders()` and soft reservations—especially handling partial fills, preventing self-trades cleanly, and ensuring `withdrawFunds()` respects cash locked in pending `BUY` orders.
- *"How did you verify your code works beyond manual menu testing?"*  
  Point to [`test/ProjectTestRunner.java`](test/ProjectTestRunner.java) (13 automated tests covering normal, invalid, empty, and edge cases) and `-Xlint:all` zero-warning compilation.
