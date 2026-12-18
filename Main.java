import enums.OrderStatus;
import enums.OrderType;
import exception.InsufficientFundsException;
import exception.InsufficientStocksException;
import exception.InvalidOrderException;
import exception.StockNotFoundException;
import exception.UserNotFoundException;
import model.Investor;
import model.Order;
import model.Stock;
import services.*;
import util.DateUtil;
import util.FileManager;
import util.InputValidator;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final UserService userService = new UserService();
    private static final StockService stockService = new StockService();
    private static final TransactionService transactionService = new TransactionService();
    private static final TradingService tradingService = new TradingService(userService, stockService, transactionService);
    private static final PortfolioService portfolioService = new PortfolioService();

    public static void main(String[] args) {
        seedInitialDemoData();

        MarketPriceSimulator marketSimulator = new MarketPriceSimulator(stockService, 5000);
        Thread marketThread = new Thread(marketSimulator, "Market-Price-Thread");
        marketThread.setDaemon(true);
        marketThread.start();

        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice;
            try {
                choice = InputValidator.readInt(scanner, "Enter your choice (0-14): ", 0, 14);
            } catch (IllegalStateException e) {
                System.out.println("\nInput stream closed. Exiting simulator.");
                break;
            }

            try {
                switch (choice) {
                    case 1:
                        handleRegisterInvestor();
                        break;
                    case 2:
                        handleViewStocks();
                        break;
                    case 3:
                        handleDepositFunds();
                        break;
                    case 4:
                        handleWithdrawFunds();
                        break;
                    case 5:
                        handlePlaceOrder(OrderType.BUY);
                        break;
                    case 6:
                        handlePlaceOrder(OrderType.SELL);
                        break;
                    case 7:
                        handleViewPortfolio();
                        break;
                    case 8:
                        handleViewTransactionHistory();
                        break;
                    case 9:
                        handleViewOrders();
                        break;
                    case 10:
                        handleCancelOrder();
                        break;
                    case 11:
                        handleViewOrderBook();
                        break;
                    case 12:
                        handleViewCompletedTrades();
                        break;
                    case 13:
                        handleExportReport();
                        break;
                    case 14:
                        handleConcurrentTradingDemo();
                        break;
                    case 0:
                        running = false;
                        System.out.println("\nThank you for using Stock Market Paper Trading Simulator. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select from 0 to 14.");
                }
            } catch (UserNotFoundException | StockNotFoundException | InsufficientFundsException
                     | InsufficientStocksException | InvalidOrderException | IllegalArgumentException e) {
                System.out.println("\n[ERROR] " + e.getMessage() + "\n");
            } catch (IllegalStateException e) {
                System.out.println("\nInput stream closed. Exiting simulator.");
                running = false;
            } catch (Exception e) {
                System.out.println("\n[UNEXPECTED ERROR] Something went wrong: " + e.getMessage() + "\n");
            }
        }

        marketSimulator.stop();
        marketThread.interrupt();
    }

    private static void seedInitialDemoData() {
        Investor rahul = userService.registerInvestor("Rahul Sharma", "rahul@example.com");
        Investor priya = userService.registerInvestor("Priya Patel", "priya@example.com");

        rahul.getPortfolio().addStock(stockService.getStock("RELIANCE"), 15, new BigDecimal("1350.00"));
        rahul.getPortfolio().addStock(stockService.getStock("TCS"), 5, new BigDecimal("3100.00"));

        priya.getPortfolio().addStock(stockService.getStock("INFY"), 25, new BigDecimal("1480.00"));
        priya.getPortfolio().addStock(stockService.getStock("ITC"), 50, new BigDecimal("440.00"));
    }

    private static void printBanner() {
        System.out.println("*****************************************************************************************");
        System.out.println("*            STOCK MARKET PAPER TRADING & PORTFOLIO TRACKER                             *");
        System.out.println("*                     Virtual NSE/BSE Simulated Exchange                                *");
        System.out.println("*****************************************************************************************");
    }

    private static void printMainMenu() {
        System.out.println("\n=========================================================================================");
        System.out.println("                                      MAIN MENU");
        System.out.println("=========================================================================================");
        System.out.println(" 1. Register New Investor               2. View Stock Catalog");
        System.out.println(" 3. Deposit Virtual Funds               4. Withdraw Virtual Funds");
        System.out.println(" 5. Place BUY Limit Order               6. Place SELL Limit Order");
        System.out.println(" 7. View Portfolio & Analytics          8. View Transaction History");
        System.out.println(" 9. View Investor Orders               10. Cancel Open Order");
        System.out.println("11. View Live Order Book               12. View Completed Trades");
        System.out.println("13. Export Portfolio Audit Report      14. Multi-Threaded Trading Demo");
        System.out.println(" 0. Exit");
        System.out.println("=========================================================================================");
    }

    private static void handleRegisterInvestor() {
        System.out.println("\n--- Investor Registration ---");
        String name = InputValidator.readNonEmptyString(scanner, "Enter Full Name: ");
        String email = InputValidator.readValidEmail(scanner, "Enter Email Address: ");
        Investor investor = userService.registerInvestor(name, email);
        System.out.println("\n>>> Registration successful!");
        System.out.println(">>> Assigned Investor ID: " + investor.getUserId());
        System.out.println(">>> Starting Virtual Cash Balance: Rs." + investor.getWallet().getBalance());
    }

    private static void handleViewStocks() {
        System.out.println("\n=========================================================================================");
        System.out.println("                               NSE/BSE STOCK CATALOG");
        System.out.println("=========================================================================================");
        System.out.printf("%-12s %-32s %-10s %-14s %-12s%n", "SYMBOL", "COMPANY NAME", "EXCHANGE", "PRICE (INR)", "CHANGE (%)");
        System.out.println("-----------------------------------------------------------------------------------------");

        Iterator<Stock> it = stockService.getAllStocks().stream()
                .sorted(Comparator.comparing(Stock::getSymbol))
                .iterator();
        while (it.hasNext()) {
            Stock s = it.next();
            System.out.printf("%-12s %-32s %-10s Rs.%-11.2f %+.2f%%%n",
                    s.getSymbol(), s.getCompanyName(), s.getExchange(), s.getPrice(), s.getChangePercentage());
        }
        System.out.println("=========================================================================================\n");
    }

    private static void handleDepositFunds() {
        System.out.println("\n--- Virtual Cash Deposit ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        System.out.printf("Current Wallet Balance: Rs.%.2f%n", investor.getWallet().getBalance());
        BigDecimal amount = InputValidator.readBigDecimal(scanner, "Enter deposit amount (Rs.): ", new BigDecimal("1.00"));

        tradingService.depositFunds(investor.getUserId(), amount);
        System.out.printf(">>> Deposit of Rs.%.2f successful! New Balance: Rs.%.2f%n", amount, investor.getWallet().getBalance());
    }

    private static void handleWithdrawFunds() {
        System.out.println("\n--- Virtual Cash Withdrawal ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        BigDecimal availableCash = tradingService.getAvailableCash(investor);
        System.out.printf("Wallet Balance: Rs.%.2f | Available to Withdraw: Rs.%.2f%n",
                investor.getWallet().getBalance(), availableCash);
        BigDecimal amount = InputValidator.readBigDecimal(scanner, "Enter withdrawal amount (Rs.): ", new BigDecimal("1.00"));

        tradingService.withdrawFunds(investor.getUserId(), amount);
        System.out.printf(">>> Withdrawal of Rs.%.2f successful! New Balance: Rs.%.2f%n", amount, investor.getWallet().getBalance());
    }

    private static void handlePlaceOrder(OrderType type) {
        System.out.println("\n--- Place " + type + " Limit Order ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);

        String symbol = InputValidator.readNonEmptyString(scanner, "Enter Stock Symbol (e.g. RELIANCE, TCS, INFY): ").toUpperCase();
        Stock stock = stockService.getStock(symbol);

        System.out.printf("Selected: %s | Current Market Price: Rs.%.2f%n", stock.getSymbol(), stock.getPrice());
        if (type == OrderType.BUY) {
            System.out.printf("Available Cash (after open order locks): Rs.%.2f%n", tradingService.getAvailableCash(investor));
        } else {
            System.out.printf("Owned %s Shares: %d | Available to Sell: %d%n",
                    stock.getSymbol(),
                    investor.getPortfolio().getQuantity(stock.getSymbol()),
                    tradingService.getAvailableShares(investor, stock.getSymbol()));
        }

        int quantity = InputValidator.readInt(scanner, "Enter Quantity of Shares: ", 1, 1000000);
        BigDecimal price = InputValidator.readBigDecimal(scanner, "Enter Limit Price (Rs.): ", new BigDecimal("0.05"));

        Order order = tradingService.placeOrder(investor.getUserId(), stock.getSymbol(), type, quantity, price);
        System.out.println("\n>>> Order processed!");
        System.out.println(">>> Order ID: " + order.getOrderId() + " | Status: " + order.getStatus()
                + " | Filled Qty: " + (order.getQuantity() - order.getRemainingQuantity())
                + " | Remaining Qty: " + order.getRemainingQuantity());
        if (order.getStatus() == OrderStatus.CANCELLED) {
            System.out.println(">>> Note: Order was automatically cancelled due to self-trade prevention.");
        }
    }

    private static void handleViewPortfolio() {
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        portfolioService.displayPortfolio(investor);

        System.out.print("Would you like to run performance analytics? (y/n): ");
        if (scanner.hasNextLine()) {
            String ans = scanner.nextLine().trim();
            if (ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes")) {
                portfolioService.displayAnalytics(investor);
            }
        }
    }

    private static void handleViewTransactionHistory() {
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        transactionService.displayInvestorTransactions(investor.getUserId());
    }

    private static void handleViewOrders() {
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        List<Order> orders = tradingService.getOrdersByInvestor(investor.getUserId());

        System.out.println("\n=========================================================================================");
        System.out.println("                               ORDER HISTORY FOR " + investor.getUserId());
        System.out.println("=========================================================================================");
        System.out.printf("%-10s %-12s %-6s %-8s %-10s %-14s %-16s %-20s%n",
                "ORD ID", "SYMBOL", "TYPE", "QTY", "REM QTY", "PRICE", "STATUS", "PLACED AT");
        System.out.println("-----------------------------------------------------------------------------------------");

        if (orders.isEmpty()) {
            System.out.println("No orders placed yet.");
        } else {
            Iterator<Order> it = orders.iterator();
            while (it.hasNext()) {
                Order o = it.next();
                System.out.printf("%-10s %-12s %-6s %-8d %-10d Rs.%-11.2f %-16s %-20s%n",
                        o.getOrderId(),
                        o.getStockSymbol(),
                        o.getOrderType(),
                        o.getQuantity(),
                        o.getRemainingQuantity(),
                        o.getPrice(),
                        o.getStatus(),
                        DateUtil.format(o.getCreatedAt()));
            }
        }
        System.out.println("=========================================================================================\n");
    }

    private static void handleCancelOrder() {
        System.out.println("\n--- Cancel Open Order ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);

        boolean hasOpen = false;
        for (Order o : tradingService.getOrdersByInvestor(investor.getUserId())) {
            if (o.isOpen()) {
                if (!hasOpen) {
                    System.out.println("Open Orders:");
                    hasOpen = true;
                }
                System.out.printf("  [%s] %s %d/%d %s @ Rs.%.2f (%s)%n",
                        o.getOrderId(), o.getOrderType(), o.getRemainingQuantity(),
                        o.getQuantity(), o.getStockSymbol(), o.getPrice(), o.getStatus());
            }
        }
        if (!hasOpen) {
            System.out.println(">>> Investor " + investor.getUserId() + " has no open orders to cancel.\n");
            return;
        }

        String orderId = InputValidator.readNonEmptyString(scanner, "Enter Order ID to Cancel: ");
        tradingService.cancelOrder(investor.getUserId(), orderId);
        System.out.println(">>> Order " + orderId.toUpperCase() + " has been successfully cancelled.");
    }

    private static void handleViewOrderBook() {
        String symbol = InputValidator.readNonEmptyString(scanner, "Enter Stock Symbol to Inspect Order Book: ").toUpperCase();
        tradingService.displayOrderBook(symbol);
    }

    private static void handleViewCompletedTrades() {
        tradingService.displayCompletedTrades();
    }

    private static void handleExportReport() {
        String filename = "portfolio_audit_report.txt";
        try {
            Collection<Investor> all = userService.getAllInvestors();
            FileManager.exportPortfolioReport(all, filename);
            System.out.println("\n>>> Portfolio and audit report successfully exported to: " + filename);
        } catch (IOException e) {
            System.out.println(">>> Failed to export report: " + e.getMessage());
        }
    }

    private static void handleConcurrentTradingDemo() {
        System.out.println("\n--- Multi-Threaded Concurrent Order Execution Demo ---");
        Investor simBuyer = userService.registerInvestor("Sim Buyer Bot", "simbuyer@exchange.in");
        Investor simSeller = userService.registerInvestor("Sim Seller Bot", "simseller@exchange.in");
        simSeller.getPortfolio().addStock(stockService.getStock("SBIN"), 50, new BigDecimal("800.00"));

        int tradesBefore = tradingService.getAllTrades().size();

        Thread buyerThread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                tradingService.placeOrder(simBuyer.getUserId(), "SBIN", OrderType.BUY, 10, new BigDecimal("825.00"));
            }
        }, "Buyer-Thread");

        Thread sellerThread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                tradingService.placeOrder(simSeller.getUserId(), "SBIN", OrderType.SELL, 10, new BigDecimal("820.00"));
            }
        }, "Seller-Thread");

        System.out.println("Starting concurrent threads: " + buyerThread.getName() + " & " + sellerThread.getName() + "...");
        buyerThread.start();
        sellerThread.start();

        try {
            buyerThread.join();
            sellerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(">>> Simulation interrupted.");
            return;
        }

        int tradesExecuted = tradingService.getAllTrades().size() - tradesBefore;
        System.out.println(">>> Both threads completed safely!");
        System.out.println(">>> Trades Executed Concurrently : " + tradesExecuted);
        System.out.printf(">>> %s (%s) -> Cash: Rs.%.2f | SBIN Shares: %d%n",
                simBuyer.getName(), simBuyer.getUserId(),
                simBuyer.getWallet().getBalance(), simBuyer.getPortfolio().getQuantity("SBIN"));
        System.out.printf(">>> %s (%s) -> Cash: Rs.%.2f | SBIN Shares: %d%n",
                simSeller.getName(), simSeller.getUserId(),
                simSeller.getWallet().getBalance(), simSeller.getPortfolio().getQuantity("SBIN"));
    }

    private static String selectInvestorId() {
        Collection<Investor> investors = userService.getAllInvestors();
        System.out.println("\nRegistered Investors:");
        Iterator<Investor> it = investors.iterator();
        while (it.hasNext()) {
            Investor inv = it.next();
            System.out.printf("  [%s] %s (Cash: Rs.%.2f)%n", inv.getUserId(), inv.getName(), inv.getWallet().getBalance());
        }
        return InputValidator.readNonEmptyString(scanner, "Enter Investor ID: ").toUpperCase();
    }
}
