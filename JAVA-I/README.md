# Stock Market Paper Trading & Portfolio Tracker

A high-performance, in-memory, console-based Java application simulating an Indian stock exchange (NSE/BSE).

---

## 1. Quick Start Guide

### Prerequisites
- JDK 17, 21, or newer (installed and accessible in your `PATH`).
- No external frameworks, databases, or build plugins are needed. Pure standard Java JDK.

### How to Compile
From the project root folder (`C:\Users\smark\JAVA-I`), run:

```bash
javac -d bin enums/*.java exception/*.java model/*.java services/*.java util/*.java Main.java
```

Or on Windows Command Prompt:
```cmd
javac -d bin enums\*.java exception\*.java model\*.java services\*.java util\*.java Main.java
```

### How to Run
```bash
java -cp bin Main
```

---

## 2. Project Architecture & Features

### Core Capabilities
1. **Multi-Investor Management**:
   - Register investors with unique sequential IDs (`INV101`, `INV102`).
   - Dedicated `Wallet` (default `₹100,000.00` virtual balance).
   - Dedicated `Portfolio` holding positions.

2. **Order Book & Matching Engine (`TradingService`)**:
   - **Buy Queue**: `PriorityQueue<Order>` sorted by Highest Price first, with timestamps resolving ties.
   - **Sell Queue**: `PriorityQueue<Order>` sorted by Lowest Price first, with timestamps resolving ties.
   - **Price Cross**: Trade matches when `Buy Limit Price >= Sell Limit Price`.
   - **Execution Price Policy**: Executed at the resting seller's limit price.
   - **Soft Reservations**: Prevents double-spending of wallet cash or overselling of shares before trade execution.
   - **Self-Trade Prevention**: Automatically protects investors from trading against their own resting orders.
   - **Full & Partial Fills**: Orders update from `PENDING` to `PARTIALLY_FILLED` to `COMPLETED`.

3. **Portfolio Analytics (Java Stream API)**:
   - Dynamic real-time calculation of invested capital, current valuation, unrealized P&L, and asset weight allocation percentages.
   - Demonstration of Java Streams: `filter()`, `map()`, `sorted()`, `reduce()`, `max()`, `min()`, and `collect()`.

4. **Financial Consistency & Auditability**:
   - Monetary figures calculated using `BigDecimal` with explicit `RoundingMode.HALF_UP`.
   - Complete ledger tracking of `DEPOSIT`, `WITHDRAW`, `BUY`, and `SELL` transactions.
   - One-click file export to `portfolio_audit_report.txt`.
