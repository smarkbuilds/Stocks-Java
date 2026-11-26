# Class Inventory (Semester 3 Java Alignment)

| Class Name | Package | Type | Description / Responsibilities | Syllabus Topics Covered (Lectures 1–31) |
|---|---|---|---|---|
| `OrderStatus` | `enums` | Enum | Defines order states: `PENDING`, `PARTIALLY_FILLED`, `COMPLETED`, `CANCELLED`, `REJECTED`. | Type safety, Enumerations |
| `OrderType` | `enums` | Enum | Identifies `BUY` or `SELL`. | Type safety |
| `TransactionType` | `enums` | Enum | Categories: `DEPOSIT`, `WITHDRAW`, `BUY`, `SELL`. | Enumerations |
| `UserType` | `enums` | Enum | Roles: `ADMIN`, `INVESTOR`. | Role modeling |
| `InsufficientFundsException` | `exception` | Class | Thrown when withdrawal or order exceeds available cash. | Lect. 10–12 (Custom unchecked exception) |
| `InsufficientStocksException` | `exception` | Class | Thrown when sell order exceeds owned shares. | Lect. 10–12 (Custom exception) |
| `InvalidOrderException` | `exception` | Class | Thrown on invalid inputs or illegal actions. | Lect. 10–12 (Defensive programming) |
| `UserNotFoundException` | `exception` | Class | Thrown when investor ID is not found. | Lect. 10–12 (Custom exception) |
| `StockNotFoundException` | `exception` | Class | Thrown when ticker symbol is not in catalog. | Lect. 10–12 (Domain exceptions) |
| `User` | `model` | Abstract Class | Base class for system actors (`userId`, `name`, `email`). | Lect. 1–5 (Abstraction, Polymorphism) |
| `Investor` | `model` | Class | Investor entity containing a `Wallet` and `Portfolio`. | Lect. 1–5 (Inheritance, Composition) |
| `Admin` | `model` | Class | Administrator model. | Lect. 1–5 (Inheritance) |
| `Wallet` | `model` | Class | Manages virtual INR cash balance. Synchronized deposit and withdraw methods. | Lect. 1–5 (Encapsulation), Lect. 30–31 (`synchronized`) |
| `Stock` | `model` | Class | Equity security entity (symbol, company, exchange, price). | Lect. 1–5 (Classes and Objects) |
| `Holding` | `model` | Class | Position in a stock, weighted average buy price, and P&L. | Lect. 1–5 (Constructors, `this`) |
| `Portfolio` | `model` | Class | Manages holdings via `HashMap`. Uses `Iterator` for total valuations. | Lect. 20–22 (`HashMap`, `Iterator`) |
| `Order` | `model` | Class | Limit order entity. Implements `Comparable<Order>` for time ordering. | Lect. 23–25 (`Comparable` interface) |
| `Trade` | `model` | Class | Executed trade audit record between buyer and seller. | Lect. 1–5 (Constructors, Encapsulation) |
| `Transaction` | `model` | Class | Financial and trading transaction ledger record. | Lect. 1–5 (Encapsulation) |
| `IdGenerator` | `util` | Class | Generates unique IDs with thread-safe `synchronized` methods. | Lect. 1–5 (`static`), Lect. 30–31 (`synchronized`) |
| `DateUtil` | `util` | Class | Centralized timestamp formatter. | Lect. 1–5 (`static` utilities) |
| `InputValidator` | `util` | Class | Console scanner validation wrapper handling user errors. | Lect. 13–15 (Console input validation) |
| `FileManager` | `util` | Class | Exports audit reports using `BufferedWriter`, `StringBuilder`, and `try-finally`. | Lect. 6–9 (`StringBuilder`), Lect. 10–12 (`try-finally`) |
| `StockService` | `services` | Class | Stock catalog management with `HashMap`. | Lect. 20–22 (`HashMap`) |
| `UserService` | `services` | Class | Investor account registry using `HashMap`. | Lect. 20–22 (`HashMap`) |
| `TransactionService` | `services` | Class | Manages transaction audit log using `ArrayList` and `Iterator`. | Lect. 16–19 (`ArrayList`), Lect. 20–22 (`Iterator`) |
| `PortfolioService` | `services` | Class | Renders portfolio tables and analytics using `Comparator` and `Collections.sort`. | Lect. 23–25 (`Comparator`, `Collections.sort`) |
| `TradingService` | `services` | Class | Order books (`PriorityQueue`), price-time matching engine, soft reservations. | Lect. 20–22 (`PriorityQueue`), Lect. 23–25 (`Comparator`), Lect. 30–31 (`synchronized`) |
| `Main` | default | Class | Console menu loop, multi-catch exception handling, and demo data setup. | Lect. 10–12 (Multi-catch), Lect. 13–15 (Menu loop) |
