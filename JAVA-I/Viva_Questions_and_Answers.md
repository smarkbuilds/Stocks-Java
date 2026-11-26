# Viva Questions & Answers

### Q1: Why did you use `PriorityQueue` for order matching instead of a simple `List`?
**Answer:** In financial exchanges, orders must adhere strictly to **Price-Time Priority**. A `PriorityQueue` provides an efficient min/max heap structure that automatically organizes resting orders. For the **Buy Queue**, highest prices are ordered at the head (using `b.getPrice().compareTo(a.getPrice())`), while for the **Sell Queue**, lowest prices are placed at the head. In case of matching prices, timestamps ensure that the earliest order executes first (FIFO).

### Q2: Why did you use `BigDecimal` instead of `double` or `float` for monetary balances?
**Answer:** `double` and `float` use binary floating-point representation (IEEE 754), which causes precision loss during rounding (e.g., `0.1 + 0.2 = 0.30000000000000004`). In financial trading applications, rounding inaccuracies lead to discrepancies in cash balances, share totals, and portfolio valuations. `BigDecimal` provides arbitrary-precision arithmetic with explicit rounding modes (like `RoundingMode.HALF_UP`).

### Q3: What are "Soft Reservations" and why are they necessary?
**Answer:** When an investor places a limit buy order for 10 shares of RELIANCE at ₹1,400 (committing ₹14,000), that money must not be used to place another buy order or withdrawn before the first order executes or cancels. Rather than locking or deducting funds prematurely, the system computes `availableBalance = wallet.balance - pendingBuyAmount`. This ensures investors cannot double-commit resources while keeping the actual cash in their wallet until trade settlement.

### Q4: How is Java Stream API used in the project?
**Answer:** Stream API is used extensively in `PortfolioService`, `Portfolio`, and `TradingService`:
- `filter()`: Separates profitable positions from loss-making positions.
- `map()` & `reduce()`: Calculates total portfolio invested value and market value across holdings.
- `max()` & `min()` with `Comparator`: Finds top-performing and weakest-performing stocks.
- `sorted()`: Sorts holdings by market weight for asset allocation breakdowns.

### Q5: How does the application prevent Self-Trades?
**Answer:** In `TradingService.matchOrders()`, before executing a trade, the engine checks if `buyOrder.getInvestorId().equalsIgnoreCase(sellOrder.getInvestorId())`. If true, the system detects a self-match and cancels the newer order, preventing an investor from artificially inflating trading volume or buying from themselves.
