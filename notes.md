# Project Context & Syllabus Notes (Semester 3 Java)

This document provides a complete guide and file-by-file context of the **Stock Market Paper Trading & Portfolio Tracker** project. The implementation is specifically written according to the **3rd Semester BTech Computer Science Java curriculum** (Lectures 1 to 31).

---

## 1. Syllabus Topic Mapping (Lectures 1 – 31)

| Lecture Range | Syllabus Topic | Where & How It Is Used in This Project |
|---|---|---|
| **Lect. 1–5** | **OOP Concepts**: Classes & Objects, Constructors, `this` / `static`, Inheritance, Polymorphism, Abstraction | - `User` is an `abstract` class extended by `Investor` and `Admin`.<br>- `this` keyword used across all model constructors.<br>- `static` used in `IdGenerator`, `DateUtil`, `InputValidator`, and `Main`.<br>- Encapsulation with private attributes and public getters/setters. |
| **Lect. 6–9** | **Strings & Formatting**: Immutability, `StringBuilder`, String formatting, Wrapper classes | - `StringBuilder` used in `FileManager.java` for efficient text report generation.<br>- `String.format()` used for tabular console alignment.<br>- Wrapper classes (`Integer.parseInt()`, `Math.min()`, `Math.max()`). |
| **Lect. 10–12** | **Exception Handling**: checked/unchecked, `try-catch-finally`, `try-with-resources`, multi-catch, `throw`/`throws`, custom exceptions | - Custom unchecked exceptions: `InsufficientFundsException`, `InsufficientStocksException`, `InvalidOrderException`, `UserNotFoundException`, `StockNotFoundException`.<br>- Multi-catch block used in `Main.java` (`catch (UserNotFoundException \| StockNotFoundException \| InsufficientFundsException ...)`).<br>- `try-with-resources` block used in `FileManager.java` to ensure `BufferedWriter` closes safely. |
| **Lect. 13–15** | **Console Coding & Input Validation**: Short console programs, debugging, input validation | - `InputValidator.java` provides helper methods to validate integers, non-empty strings, and positive amounts.<br>- Menu loop in `Main.java` recovers from invalid choices without crashing. |
| **Lect. 16–19** | **Collections Framework**: When to use `ArrayList`, choosing appropriate collections | - `ArrayList` used for storing lists of transactions, order history, and executed trades. |
| **Lect. 20–22** | **Map & Queue Implementations & Traversals**: `HashMap`, `Queue` / `PriorityQueue`, `Iterator` | - `HashMap<String, Holding>` stores stock portfolios.<br>- `HashMap<String, Stock>` stores the stock catalog.<br>- `HashMap<String, Investor>` stores user accounts.<br>- `PriorityQueue<Order>` implements the buy and sell order books.<br>- Explicit `Iterator` traversal used across `TransactionService`, `PortfolioService.displayPortfolio()`, `FileManager`, and `Main`. |
| **Lect. 23–25** | **Comparable, Comparator & Stream API**: Applications of sorting, Lambdas, Streams | - `Order` implements `Comparable<Order>` for chronological ordering.<br>- Lambda `Comparator<Order>` used in `TradingService` for Price-Time order book priority.<br>- Java Stream API (`filter`, `map`, `reduce`, `max`, `min`, `sorted`, `collect`) used in `Portfolio`, `PortfolioService`, `TransactionService`, and `Main`. |
| **Lect. 26–31** | **Multithreading & Synchronization**: `Runnable`, `Thread`, `volatile`, critical sections, `synchronized` | - `MarketPriceSimulator` implements `Runnable` as a background daemon thread updating `Stock` prices periodically.<br>- `Main` Option 14 spawns concurrent `Buyer-Thread` and `Seller-Thread` workers using `start()` and `join()`.<br>- `synchronized` methods in `Wallet`, `Portfolio`, `Stock`, `IdGenerator`, and `TradingService` prevent race conditions. |

---

## 2. File-by-File Breakdown & Context

### `Main.java` (Root)
- **Role:** The console entry point for the application.
- **Responsibilities:**
  - Displays the user menu with 15 actions (`0–14`) and manages the `MarketPriceSimulator` background thread.
  - Seeds initial demo investors (`Rahul` and `Priya`) with sample holdings for easy testing.
  - Catches business and input exceptions cleanly using multi-catch syntax so the application never abruptly crashes.

---

### Package: `enums/`
1. **`OrderStatus.java`**:
   - Tracks order states: `PENDING`, `PARTIALLY_FILLED`, `COMPLETED`, `CANCELLED`, `REJECTED`.
2. **`OrderType.java`**:
   - Identifies `BUY` vs. `SELL` orders.
3. **`TransactionType.java`**:
   - Tracks cash and share movement types: `DEPOSIT`, `WITHDRAW`, `BUY`, `SELL`.
4. **`UserType.java`**:
   - Distinguishes roles (`INVESTOR` and `ADMIN`).

---

### Package: `exception/`
All exceptions inherit from `RuntimeException` for clean domain modeling:
1. **`InsufficientFundsException.java`**: Thrown when wallet balance or soft cash reservation is insufficient.
2. **`InsufficientStocksException.java`**: Thrown when an investor attempts to sell more shares than they own.
3. **`InvalidOrderException.java`**: Thrown on illegal order inputs (e.g., negative price, zero quantity).
4. **`UserNotFoundException.java`**: Thrown when querying a non-existent investor ID.
5. **`StockNotFoundException.java`**: Thrown when entering an unknown ticker symbol.

---

### Package: `model/`
1. **`User.java`**: `abstract` base class demonstrating OOP inheritance and polymorphism with `displayProfile()`.
2. **`Investor.java`**: Extends `User`. Composes a `Wallet` and a `Portfolio`.
3. **`Admin.java`**: Extends `User` for future administrative controls.
4. **`Wallet.java`**: Encapsulates an investor's virtual cash balance in INR. All balance updates are `synchronized`.
5. **`Stock.java`**: Represents an equity security (symbol, company name, exchange, price, previous close).
6. **`Holding.java`**: Represents an investor's position in a stock. Recomputes weighted average buy price when additional shares are accumulated.
7. **`Portfolio.java`**: Uses a `HashMap<String, Holding>` to manage stock holdings. Traverses holdings using standard `Iterator` patterns.
8. **`Order.java`**: Limit order entity. Implements `Comparable<Order>` for time ordering.
9. **`Trade.java`**: Immutable record of an executed match between buyer and seller.
10. **`Transaction.java`**: Audit log entry for financial deposits, withdrawals, and trade settlements.

---

### Package: `services/`
1. **`StockService.java`**: Pre-loads Indian blue-chip stocks (`RELIANCE`, `TCS`, `INFY`, `HDFCBANK`, `ITC`, `TATAMOTORS`, `SBIN`) and allows dynamic price updates.
2. **`UserService.java`**: In-memory repository for registered investors using `HashMap<String, Investor>`.
3. **`TradingService.java`**:
   - Maintains order books using `PriorityQueue<Order>`.
   - Highest Buy Price priority (`o2.getPrice().compareTo(o1.getPrice())`).
   - Lowest Sell Price priority (`o1.getPrice().compareTo(o2.getPrice())`).
   - Ties broken by timestamp (`o1.getCreatedAt().compareTo(o2.getCreatedAt())`).
   - Implements **Soft Reservations** to prevent double spending.
   - Prevents **Self-Trades** when the same investor is on both sides.
4. **`PortfolioService.java`**: Renders portfolio holdings tables (`Iterator`) and performance analytics using the Java Stream API (`filter`, `count`, `max`, `min`, `sorted`, `collect`).
5. **`TransactionService.java`**: Records and lists transaction audit history using `ArrayList` and `Iterator`.

---

### Package: `util/`
1. **`IdGenerator.java`**: Generates sequential IDs (`INV101`, `ORD501`, `TRD1001`, `TXN5001`) with `synchronized` methods.
2. **`DateUtil.java`**: Utility to format `LocalDateTime` into `dd-MM-yyyy HH:mm:ss`.
3. **`InputValidator.java`**: Safe console scanner helper with `try-catch` loops.
4. **`FileManager.java`**: Exports UTF-8 audit reports using `BufferedWriter` and `StringBuilder` with a clean `try-with-resources` block.

---

## 3. How to Answer Viva Questions Confidently
1. **Why `PriorityQueue`?**
   - *"In an exchange, buy orders with the highest bid price and sell orders with the lowest ask price must be matched first. PriorityQueue acts as a heap that maintains price-time priority automatically."*
2. **Why `synchronized`?**
   - *"To prevent race conditions. If two orders or a deposit and order match execute at the same moment, synchronized prevents balance corruption."*
3. **Why `Iterator`?**
   - *"Iterator allows safe traversal over Collection elements without exposing underlying data structures."*
