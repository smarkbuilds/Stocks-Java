# Stock Market Paper Trading & Portfolio Tracker

A console-based, in-memory Java application that simulates an Indian stock exchange (NSE/BSE) limit-order book, matching engine, virtual wallet management, portfolio valuation, analytics, and audit reporting.

---

## 1. Project Overview

**Stock Market Paper Trading & Portfolio Tracker** allows multiple investors to practice equity trading using virtual Indian Rupee (INR) funds without real financial risk. It models core exchange mechanics—including price-time priority limit order matching, partial fills, soft cash/share reservations, self-trade prevention, weighted-average cost tracking, and audit logging—using pure Core Java (JDK standard library, zero external frameworks).

---

## 2. Problem Statement & Objectives

### Problem Statement
Beginners and computer science learners who want to understand how stock exchanges match buy and sell orders, manage investor cash/share reservations, and compute real-time portfolio Profit & Loss (P&L) often lack a transparent, self-contained simulator that demonstrates both financial accuracy and core Java data structures.

### Objectives
1. Simulate realistic **limit-order trading** (`BUY` and `SELL`) using Price-Time Priority order books.
2. Enforce **financial integrity** using `BigDecimal` arithmetic (`RoundingMode.HALF_UP`) and **soft reservations** so investors cannot double-spend cash or oversell shares.
3. Provide **real-time portfolio valuation and analytics** (unrealized P&L, top/weakest performer, allocation weights) using Java Collections and the Stream API.
4. Maintain an **audit trail** of executed trades and wallet/trading transactions, with export to a formatted text report.
5. Demonstrate clean **Object-Oriented Programming (OOP)**, **custom exception handling**, **input validation**, **thread-safe synchronization**, and **automated testing** using only the standard JDK.

---

## 3. Features & Functionalities

1. **Investor Registration & OOP Hierarchy (`Main`, `UserService`, `User`, `Investor`, `Admin`)**:
   - Registers investors with sequential IDs (`INV101`, `INV102`, ...), validated email addresses, a virtual `Wallet` starting at `Rs.100000.00`, and a `Portfolio`.
   - `Investor` and `Admin` extend the `abstract` `User` class and implement `displayProfile()`.
2. **Pre-Loaded NSE/BSE Stock Catalog (`StockService`, `Stock`)**:
   - Includes 7 Indian equities (`RELIANCE`, `TCS`, `INFY`, `HDFCBANK`, `ITC`, `TATAMOTORS`, `SBIN`) sorted alphabetically in the catalog view.
   - Tracks Last Traded Price (LTP), `previousClose`, and daily change percentage, updating automatically whenever a trade executes.
3. **Virtual Wallet & Cash Management (`Wallet`, `TradingService`)**:
   - Supports deposits and withdrawals with strict validation.
   - Prevents withdrawing funds locked in open `BUY` orders.
4. **Limit-Order Book & Matching Engine (`TradingService`, `Order`, `Trade`)**:
   - Maintains separate `PriorityQueue<Order>` buy and sell books per stock symbol.
   - Matches crossing orders (`Buy Price >= Sell Price`) at the resting seller's limit price.
   - Supports **full fills** and **partial fills** (`PENDING` -> `PARTIALLY_FILLED` -> `COMPLETED`).
   - Enforces **Soft Reservations** for both cash (on `BUY` orders) and shares (on `SELL` orders).
   - Enforces **Self-Trade Prevention** by cancelling the newer crossing order from the same investor.
   - Supports **Order Cancellation** (`CANCELLED`), immediately releasing locked cash or shares.
5. **Portfolio Valuation & Stream Analytics (`Portfolio`, `Holding`, `PortfolioService`)**:
   - Computes weighted-average buy price across multiple purchases of the same stock.
   - Displays invested value, current market value, unrealized P&L, and total net worth (`Cash + Stock Value`).
   - Runs analytics showing profitable/loss/break-even position counts, top performer, weakest performer, largest allocation, and sorted asset allocation weights.
6. **Transaction & Trade Audit Logs (`TransactionService`, `Transaction`, `Trade`)**:
   - Records `DEPOSIT`, `WITHDRAW`, `BUY`, and `SELL` ledger entries plus pairwise `Trade` execution records.
7. **Audit Report Export (`FileManager`)**:
   - Exports a formatted UTF-8 text report (`portfolio_audit_report.txt`) summarizing all investors, cash balances, holdings, P&L, and net worth.
8. **Multithreading & Concurrency (`MarketPriceSimulator`, `Main` Option 14)**:
   - A background daemon thread (`MarketPriceSimulator implements Runnable`) updates stock prices every 5 seconds using `synchronized` methods without blocking the console menu.
   - Menu option `14` spawns concurrent `Buyer-Thread` and `Seller-Thread` workers (`Thread.start()` / `join()`) placing simultaneous limit orders through `synchronized` `TradingService`.

---

## 4. Technologies & Java Concepts Used

- **Language & Runtime**: Core Java (Standard JDK; tested on JDK 27.0.1.1, compatible with JDK 17+).
- **External Libraries**: None (100% standard JDK).
- **OOP Principles**:
  - **Abstraction**: `abstract class User` with `abstract void displayProfile()`.
  - **Inheritance**: `Investor extends User`, `Admin extends User`.
  - **Polymorphism**: Method overriding (`displayProfile()`), constructor overloading (`Stock`, `Wallet`).
  - **Encapsulation**: Private/protected fields with validation in `Wallet`, `Holding`, `Stock`, `Order`, `Portfolio`.
- **Precision Arithmetic**: `java.math.BigDecimal` with `RoundingMode.HALF_UP`.
- **Date/Time**: `java.time.LocalDateTime` and `DateTimeFormatter` in `DateUtil`.
- **Exception Handling**: 5 custom `RuntimeException` subclasses + multi-catch in `Main` + `try-with-resources` in `FileManager`.
- **Concurrency & Multithreading**: `MarketPriceSimulator` (`Runnable` daemon thread with `volatile` stop flag and `Thread.sleep`), worker `Thread`s with `join()` in `Main` option `14`, and `synchronized` methods on shared state (`Wallet`, `Stock`, `Holding`, `Portfolio`, `IdGenerator`, `UserService`, `StockService`, `TransactionService`, `TradingService`).

---

## 5. Project Architecture & Folder Structure

The project follows a layered package architecture separating entry-point UI, domain models, business services, utilities, enums, exceptions, and tests:

```text
JAVA-I/
├── Main.java                       # Console entry point, menu loop (options 0-14), demo data seeding
├── enums/
│   ├── OrderStatus.java            # PENDING, PARTIALLY_FILLED, COMPLETED, CANCELLED, REJECTED
│   ├── OrderType.java              # BUY, SELL
│   ├── TransactionType.java        # DEPOSIT, WITHDRAW, BUY, SELL
│   └── UserType.java               # ADMIN, INVESTOR
├── exception/
│   ├── InsufficientFundsException.java
│   ├── InsufficientStocksException.java
│   ├── InvalidOrderException.java
│   ├── StockNotFoundException.java
│   └── UserNotFoundException.java
├── model/
│   ├── User.java                   # Abstract base class for users
│   ├── Investor.java               # Extends User; owns Wallet and Portfolio
│   ├── Admin.java                  # Extends User; represents exchange admin
│   ├── Wallet.java                 # Encapsulates INR cash balance
│   ├── Stock.java                  # Equity metadata, LTP, and daily change %
│   ├── Holding.java                # Stock position with weighted average buy price
│   ├── Portfolio.java              # Map of stock symbol -> Holding
│   ├── Order.java                  # Limit order implementing Comparable<Order>
│   ├── Trade.java                  # Executed match record between buyer and seller
│   └── Transaction.java            # Cash/trade audit ledger entry
├── services/
│   ├── MarketPriceSimulator.java   # Background daemon Runnable updating stock prices
│   ├── UserService.java            # Investor registration and lookup
│   ├── StockService.java           # Stock catalog and price updates
│   ├── TransactionService.java     # Transaction ledger storage and display
│   ├── PortfolioService.java       # Portfolio tables and Stream-based analytics
│   └── TradingService.java         # Order books, matching engine, soft reservations
├── util/
│   ├── DateUtil.java               # Centralized dd-MM-yyyy HH:mm:ss formatter
│   ├── FileManager.java            # UTF-8 audit report export using try-with-resources
│   ├── IdGenerator.java            # Synchronized sequential ID & sequence generators
│   └── InputValidator.java         # Defensive Scanner helpers for console input
├── test/
│   └── ProjectTestRunner.java      # Pure-Java unit & integration test suite (13 test cases)
├── .gitignore                      # Ignores bin/, *.class, generated reports, IDE/OS files
├── README.md                       # Project documentation
├── VIVA_PREPARATION.md             # Technical deep-dive and 26+ viva Q&As
├── CLASS_INVENTORY.md              # Class-by-class reference table
└── notes.md                        # Curriculum alignment notes
```

---

## 6. Explanation of Major Modules & Classes

- **`Main`**: Initializes the services, seeds two demo investors (`INV101` Rahul Sharma and `INV102` Priya Patel with sample holdings), starts the `MarketPriceSimulator` daemon thread, runs the interactive menu (`0-14`), and handles all business exceptions through a single multi-catch block so the app never crashes on bad user actions.
- **`TradingService`**: The core engine. Maintains `buyOrders` and `sellOrders` per symbol, validates soft reservations before queuing orders, runs `matchOrders()` on every order submission, handles `cancelOrder()`, prevents self-trades, and exposes `depositFunds()` / `withdrawFunds()` respecting locked cash.
- **`Portfolio` & `Holding`**: `Holding` maintains quantity and weighted-average buy price (`addShares`, `reduceShares`, `getProfitLoss`). `Portfolio` maps normalized stock symbols to `Holding` objects and aggregates totals.
- **`PortfolioService`**: Formats portfolio valuation tables (`Iterator` traversal) and computes position breakdowns, top/weakest performer, largest holding, and sorted allocation percentages using Java Streams.
- **`InputValidator`**: Wraps `Scanner` input loops for integers, `BigDecimal` amounts, non-empty strings, email validation, and EOF protection.

---

## 7. Data Flow & Application Workflow

1. **Startup**: `Main.main()` calls `seedInitialDemoData()`, creating `INV101` and `INV102` with `Rs.100000.00` cash each and initial equity holdings.
2. **Order Submission**: User selects option `5` (BUY) or `6` (SELL) -> `Main` validates investor, stock symbol, quantity, and limit price -> calls `TradingService.placeOrder()`.
3. **Reservation Check**:
   - `BUY`: Checks `walletBalance - pendingBuyAmount >= limitPrice * quantity`.
   - `SELL`: Checks `ownedShares - pendingSellQuantity >= quantity`.
4. **Queue & Match**: Order is added to `allOrders` and offered to the stock's `PriorityQueue`. `matchOrders(symbol)` compares top `BUY` and `SELL` orders while `buyPrice >= sellPrice`.
5. **Settlement**: When matched, `Wallet` cash and `Portfolio` shares transfer between buyer and seller at `sellOrder.getPrice()`, `Order.fill()` updates statuses, a `Trade` is recorded, `TransactionService` logs `BUY` and `SELL` transactions, and `StockService.updateStockPrice()` updates LTP.
6. **Reporting**: Users inspect portfolios/analytics (`7`), transactions (`8`), orders (`9`), live order book (`11`), completed trades (`12`), or export `portfolio_audit_report.txt` (`13`).

---

## 8. File Handling Explanation (In-Memory State + File Export)

> **Note on Persistence**: This simulator uses **in-memory** Java Collections (not JDBC or an external SQL database) for trading state during a session, combined with **file handling** for persistent audit report export.

- **`util/FileManager.java`**: Uses `Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)` inside a **try-with-resources** block so the `BufferedWriter` is automatically closed even if an `IOException` occurs.
- Uses `StringBuilder` to format the report header and `Iterator<Investor>` / `Iterator<Holding>` to write each investor's cash balance, holdings, P&L, and net worth to `portfolio_audit_report.txt`.

---

## 9. Collections & Stream API Usage

| Collection / Stream Feature | Where Used | Purpose |
|---|---|---|
| `HashMap<String, Investor>` | `UserService` | O(1) lookup of investors by normalized ID |
| `HashMap<String, Stock>` | `StockService` | O(1) lookup of stocks by ticker symbol |
| `HashMap<String, Holding>` | `Portfolio` | O(1) lookup and update of investor stock positions |
| `HashMap<String, PriorityQueue<Order>>` | `TradingService` | Separate buy and sell order books per stock symbol |
| `PriorityQueue<Order>` | `TradingService` | Heap-based Price-Time Priority ordering of open orders |
| `ArrayList<Order>`, `ArrayList<Trade>`, `ArrayList<Transaction>` | `TradingService`, `TransactionService` | Chronological history logs |
| `Iterator<T>` | `Main`, `PortfolioService`, `TransactionService`, `FileManager` | Safe sequential traversal of collections |
| Stream `filter`, `count`, `max`, `min`, `sorted`, `collect` | `PortfolioService.displayAnalytics()` | Profit/loss counts, best/worst stock, sorted allocation weights |
| Stream `map` + `reduce` | `Portfolio` (`getTotalInvestedValue`, `getTotalCurrentValue`) | Summing BigDecimal valuations across holdings |
| Stream `filter`, `sorted` | `TradingService`, `TransactionService` | Filtering transactions by investor and sorting display order book |
| Stream `sorted` | `Main.handleViewStocks()` | Sorting stock catalog alphabetically by symbol |

---

## 10. Prerequisites, Installation & Execution Instructions

### Prerequisites
- **Java Development Kit (JDK) 17 or newer** (verified on JDK 27.0.1.1).
- No Maven, Gradle, database server, or third-party JARs required.

### Clone & Compile
```bash
git clone <your-repository-url>
cd JAVA-I
mkdir bin
javac -encoding UTF-8 -d bin enums/*.java exception/*.java model/*.java services/*.java util/*.java test/*.java Main.java
```

*(On Windows PowerShell, create `bin` with `New-Item -ItemType Directory -Force bin | Out-Null` and run the same `javac` command.)*

### Run the Application
```bash
java -cp bin Main
```

---

## 11. Testing Instructions & Test Evidence

### Automated Test Suite
The project includes a self-contained test suite in [`test/ProjectTestRunner.java`](test/ProjectTestRunner.java) covering normal flows, invalid inputs, empty inputs, and edge cases:

```bash
java -cp bin test.ProjectTestRunner
```

### Verified Test Evidence
Compiled with `javac -encoding UTF-8 -Xlint:all` (exit code `0`, 0 warnings) and executed `test.ProjectTestRunner`:
- **14 / 14 test suites passed** (`Failed=0`, exit code `0`):
  1. Investor registration, trimming, email validation, unknown/empty ID lookup
  2. `User` -> `Admin` / `Investor` polymorphism
  3. `Wallet` deposit, withdrawal, `HALF_UP` rounding, negative/zero/overdraft rejections
  4. `StockService` case-insensitive lookup, price update, change %, missing/empty symbol
  5. `Portfolio` weighted average buy price, Stream totals, oversell protection, zero-qty removal
  6. Full order match, settlement at resting seller price, trade/transaction/LTP updates
  7. Partial fills and strict Price-Time Priority ordering across 3 buyers
  8. Soft reservations blocking double-spend BUY, oversell SELL, and locked-cash withdrawals
  9. Order cancellation releasing reserved cash, unauthorized/repeat cancellation rejection
  10. Self-trade prevention cancelling the newer crossing order deterministically
  11. `PortfolioService` analytics on empty and mixed profit/loss portfolios
  12. `InputValidator` recovery on invalid integers, out-of-range choices, bad decimals, bad emails, and EOF
  13. `FileManager` UTF-8 export verification and empty-path rejection
  14. Multithreaded concurrent trading (4 worker threads + `MarketPriceSimulator` daemon thread) verifying cash and share conservation

Also verified end-to-end via interactive console execution (`java -cp bin Main`) across menu options `0-14` including invalid menu input recovery, order matching, cancellation, analytics, concurrent trading simulation, and `portfolio_audit_report.txt` generation.

---

## 12. Known Limitations & Future Improvements

### Known Limitations
1. **In-Memory Session State**: Investors, orders, and trades reset when the application exits (only the formatted audit report is persisted to disk).
2. **Limit Orders Only**: Market orders, stop-loss orders, and Good-Till-Cancelled (GTC) expiry rules are not implemented.
3. **Simulated Market Feed**: Stock prices fluctuate slightly (`-1%` to `+1%`) via `MarketPriceSimulator` and update on trades, rather than connecting to a live NSE/BSE API.
4. **Console Interface**: Interaction is text-based via `Scanner` rather than a GUI or web interface.

### Future Improvements
1. **JDBC / SQLite Persistence**: Persist investors, holdings, orders, and trades across restarts.
2. **Market & Stop-Loss Orders**: Extend `OrderType` and matching logic in `TradingService`.
3. **Admin Price Feed / Simulation**: Expose `StockService.updateStockPrice()` via an authenticated admin menu or scheduled market tick thread.
4. **CSV/JSON Export & Import**: Allow reloading portfolios and order history from files.
