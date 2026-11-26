import enums.OrderStatus;
import enums.OrderType;
import enums.TransactionType;
import exception.InsufficientFundsException;
import exception.InsufficientStocksException;
import exception.InvalidOrderException;
import exception.UserNotFoundException;
import model.Holding;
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
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static UserService userService = new UserService();
    private static StockService stockService = new StockService();
    private static TransactionService transactionService = new TransactionService();
    private static TradingService tradingService = new TradingService(userService, stockService, transactionService);
    private static PortfolioService portfolioService = new PortfolioService();

    public static void main(String[] args) {
        seedInitialDemoData();
        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputValidator.readInt(scanner, "Enter your choice (0-13): ", 0, 13);
            
            // Lecture 10-12: Multi-catch and structured exception handling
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
                    case 0:
                        running = false;
                        System.out.println("\nThank you for using Stock Market Paper Trading Simulator. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select from 0 to 13.");
                }
            } catch (UserNotFoundException | InsufficientFundsException | InsufficientStocksException | InvalidOrderException e) {
                System.out.println("\n[ERROR] " + e.getMessage() + "\n");
            } catch (Exception e) {
                System.out.println("\n[UNEXPECTED ERROR] Something went wrong: " + e.getMessage() + "\n");
            }
        }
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
        // Lecture 6-9: String formatting & methods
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
        System.out.println("13. Export Portfolio Audit Report       0. Exit");
        System.out.println("=========================================================================================");
    }

    private static void handleRegisterInvestor() {
        System.out.println("\n--- Investor Registration ---");
        String name = InputValidator.readNonEmptyString(scanner, "Enter Full Name: ");
        String email = InputValidator.readNonEmptyString(scanner, "Enter Email Address: ");
        Investor investor = userService.registerInvestor(name, email);
        System.out.println("\n>>> Registration successful!");
        System.out.println(">>> Assigned Investor ID: " + investor.getUserId());
        System.out.println(">>> Starting Virtual Cash Balance: ₹" + investor.getWallet().getBalance());
    }

    private static void handleViewStocks() {
        System.out.println("\n=========================================================================================");
        System.out.println("                               NSE/BSE STOCK CATALOG");
        System.out.println("=========================================================================================");
        System.out.printf("%-12s %-32s %-10s %-14s %-12s\n", "SYMBOL", "COMPANY NAME", "EXCHANGE", "PRICE (INR)", "CHANGE (%)");
        System.out.println("-----------------------------------------------------------------------------------------");
        
        // Lecture 20-22: Iterator traversal
        Iterator<Stock> it = stockService.getAllStocks().iterator();
        while (it.hasNext()) {
            Stock s = it.next();
            System.out.printf("%-12s %-32s %-10s ₹%-13.2f %+.2f%%\n",
                    s.getSymbol(), s.getCompanyName(), s.getExchange(), s.getPrice(), s.getChangePercentage());
        }
        System.out.println("=========================================================================================\n");
    }

    private static void handleDepositFunds() {
        System.out.println("\n--- Virtual Cash Deposit ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        BigDecimal amount = InputValidator.readBigDecimal(scanner, "Enter deposit amount (₹): ", new BigDecimal("1.00"));

        investor.getWallet().deposit(amount);
        transactionService.recordTransaction(investor.getUserId(), TransactionType.DEPOSIT, "-", 0, amount);

        System.out.printf(">>> Deposit of ₹%.2f successful! New Balance: ₹%.2f\n", amount, investor.getWallet().getBalance());
    }

    private static void handleWithdrawFunds() {
        System.out.println("\n--- Virtual Cash Withdrawal ---");
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        BigDecimal amount = InputValidator.readBigDecimal(scanner, "Enter withdrawal amount (₹): ", new BigDecimal("1.00"));

        investor.getWallet().withdraw(amount);
        transactionService.recordTransaction(investor.getUserId(), TransactionType.WITHDRAW, "-", 0, amount);

        System.out.printf(">>> Withdrawal of ₹%.2f successful! New Balance: ₹%.2f\n", amount, investor.getWallet().getBalance());
    }

    private static void handlePlaceOrder(OrderType type) {
        System.out.println("\n--- Place " + type + " Limit Order ---");
        String id = selectInvestorId();
        String symbol = InputValidator.readNonEmptyString(scanner, "Enter Stock Symbol (e.g. RELIANCE, TCS, INFY): ").toUpperCase();

        if (!stockService.hasStock(symbol)) {
            System.out.println("Error: Stock symbol '" + symbol + "' does not exist in catalog.");
            return;
        }

        int quantity = InputValidator.readInt(scanner, "Enter Quantity of Shares: ", 1, 1000000);
        BigDecimal price = InputValidator.readBigDecimal(scanner, "Enter Limit Price (₹): ", new BigDecimal("0.05"));

        Order order = tradingService.placeOrder(id, symbol, type, quantity, price);
        System.out.println("\n>>> Order created successfully!");
        System.out.println(">>> Order ID: " + order.getOrderId() + " | Status: " + order.getStatus() + " | Remaining Qty: " + order.getRemainingQuantity());
    }

    private static void handleViewPortfolio() {
        String id = selectInvestorId();
        Investor investor = userService.getInvestor(id);
        portfolioService.displayPortfolio(investor);

        System.out.print("Would you like to run performance analytics? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes")) {
            portfolioService.displayAnalytics(investor);
        }
    }

    private static void handleViewTransactionHistory() {
        String id = selectInvestorId();
        transactionService.displayInvestorTransactions(id);
    }

    private static void handleViewOrders() {
        String id = selectInvestorId();
        List<Order> orders = tradingService.getOrdersByInvestor(id);

        System.out.println("\n=========================================================================================");
        System.out.println("                               ORDER HISTORY FOR " + id);
        System.out.println("=========================================================================================");
        System.out.printf("%-10s %-12s %-6s %-8s %-12s %-14s %-16s %-18s\n",
                "ORD ID", "SYMBOL", "TYPE", "QTY", "REM QTY", "PRICE", "STATUS", "PLACED AT");
        System.out.println("-----------------------------------------------------------------------------------------");

        if (orders.isEmpty()) {
            System.out.println("No orders placed yet.");
        } else {
            // Lecture 20-22: Iterator traversal
            Iterator<Order> it = orders.iterator();
            while (it.hasNext()) {
                Order o = it.next();
                System.out.printf("%-10s %-12s %-6s %-8d %-12d ₹%-13.2f %-16s %-18s\n",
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
        String orderId = InputValidator.readNonEmptyString(scanner, "Enter Order ID to Cancel: ");

        tradingService.cancelOrder(id, orderId);
        System.out.println(">>> Order " + orderId + " has been successfully cancelled.");
    }

    private static void handleViewOrderBook() {
        String symbol = InputValidator.readNonEmptyString(scanner, "Enter Stock Symbol to Inspect Order Book: ").toUpperCase();
        if (!stockService.hasStock(symbol)) {
            System.out.println("Error: Stock symbol '" + symbol + "' does not exist in catalog.");
            return;
        }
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

    private static String selectInvestorId() {
        Collection<Investor> investors = userService.getAllInvestors();
        System.out.println("\nRegistered Investors:");
        Iterator<Investor> it = investors.iterator();
        while (it.hasNext()) {
            Investor inv = it.next();
            System.out.printf("  [%s] %s (Cash: ₹%.2f)\n", inv.getUserId(), inv.getName(), inv.getWallet().getBalance());
        }
        return InputValidator.readNonEmptyString(scanner, "Enter Investor ID: ").toUpperCase();
    }
}
