package services;

import enums.OrderStatus;
import enums.OrderType;
import enums.TransactionType;
import exception.InsufficientFundsException;
import exception.InsufficientStocksException;
import exception.InvalidOrderException;
import model.*;
import util.DateUtil;
import util.IdGenerator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class TradingService {
    private UserService userService;
    private StockService stockService;
    private TransactionService transactionService;

    // Lecture 20-22: HashMap and PriorityQueue
    private Map<String, PriorityQueue<Order>> buyOrders;
    private Map<String, PriorityQueue<Order>> sellOrders;

    // Lecture 16-19: ArrayList
    private List<Order> allOrders;
    private List<Trade> trades;

    public TradingService(UserService userService, StockService stockService, TransactionService transactionService) {
        this.userService = userService;
        this.stockService = stockService;
        this.transactionService = transactionService;
        this.buyOrders = new HashMap<String, PriorityQueue<Order>>();
        this.sellOrders = new HashMap<String, PriorityQueue<Order>>();
        this.allOrders = new ArrayList<Order>();
        this.trades = new ArrayList<Trade>();
    }

    // Lecture 23-25: Comparator for PriorityQueue
    private synchronized PriorityQueue<Order> getBuyQueue(String symbol) {
        String sym = symbol.toUpperCase();
        if (!buyOrders.containsKey(sym)) {
            // Highest price first; if same price, earlier order first
            PriorityQueue<Order> pq = new PriorityQueue<Order>(new Comparator<Order>() {
                @Override
                public int compare(Order o1, Order o2) {
                    int priceComp = o2.getPrice().compareTo(o1.getPrice());
                    if (priceComp != 0) {
                        return priceComp;
                    }
                    return o1.getCreatedAt().compareTo(o2.getCreatedAt());
                }
            });
            buyOrders.put(sym, pq);
        }
        return buyOrders.get(sym);
    }

    private synchronized PriorityQueue<Order> getSellQueue(String symbol) {
        String sym = symbol.toUpperCase();
        if (!sellOrders.containsKey(sym)) {
            // Lowest price first; if same price, earlier order first
            PriorityQueue<Order> pq = new PriorityQueue<Order>(new Comparator<Order>() {
                @Override
                public int compare(Order o1, Order o2) {
                    int priceComp = o1.getPrice().compareTo(o2.getPrice());
                    if (priceComp != 0) {
                        return priceComp;
                    }
                    return o1.getCreatedAt().compareTo(o2.getCreatedAt());
                }
            });
            sellOrders.put(sym, pq);
        }
        return sellOrders.get(sym);
    }

    public synchronized Order placeOrder(String investorId, String symbol, OrderType type, int quantity, BigDecimal price) {
        Investor investor = userService.getInvestor(investorId);
        Stock stock = stockService.getStock(symbol);

        if (type == null) {
            throw new InvalidOrderException("Order type cannot be null.");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("Order quantity must be positive.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderException("Limit price must be greater than zero.");
        }

        BigDecimal scaledPrice = price.setScale(2, RoundingMode.HALF_UP);
        String sym = stock.getSymbol();

        // Soft reservation checks
        if (type == OrderType.BUY) {
            BigDecimal pendingBuyTotal = getPendingBuyAmount(investor.getUserId());
            BigDecimal requiredAmount = scaledPrice.multiply(new BigDecimal(quantity));
            BigDecimal availableCash = investor.getWallet().getBalance().subtract(pendingBuyTotal);

            if (availableCash.compareTo(requiredAmount) < 0) {
                throw new InsufficientFundsException(
                        "Insufficient available funds! Wallet Cash: ₹" + investor.getWallet().getBalance() +
                        ", Locked in open orders: ₹" + pendingBuyTotal +
                        ", Required: ₹" + requiredAmount);
            }
        } else {
            int pendingSellQty = getPendingSellQuantity(investor.getUserId(), sym);
            int ownedQty = investor.getPortfolio().getQuantity(sym);
            int availableShares = ownedQty - pendingSellQty;

            if (availableShares < quantity) {
                throw new InsufficientStocksException(
                        "Insufficient available shares for " + sym + "! Owned: " + ownedQty +
                        ", Locked in open sell orders: " + pendingSellQty +
                        ", Required: " + quantity);
            }
        }

        String orderId = IdGenerator.nextOrderId();
        Order order = new Order(orderId, investor.getUserId(), sym, type, quantity, scaledPrice);
        allOrders.add(order);

        if (type == OrderType.BUY) {
            getBuyQueue(sym).offer(order);
        } else {
            getSellQueue(sym).offer(order);
        }

        // Call matching engine
        matchOrders(sym);

        return order;
    }

    private synchronized BigDecimal getPendingBuyAmount(String investorId) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (o.getInvestorId().equalsIgnoreCase(investorId) && o.isOpen() && o.getOrderType() == OrderType.BUY) {
                BigDecimal orderCost = o.getPrice().multiply(new BigDecimal(o.getRemainingQuantity()));
                total = total.add(orderCost);
            }
        }
        return total;
    }

    private synchronized int getPendingSellQuantity(String investorId, String symbol) {
        int total = 0;
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (o.getInvestorId().equalsIgnoreCase(investorId) && o.isOpen() && o.getOrderType() == OrderType.SELL && o.getStockSymbol().equalsIgnoreCase(symbol)) {
                total += o.getRemainingQuantity();
            }
        }
        return total;
    }

    public synchronized void matchOrders(String symbol) {
        PriorityQueue<Order> buyers = getBuyQueue(symbol);
        PriorityQueue<Order> sellers = getSellQueue(symbol);

        while (!buyers.isEmpty() && !sellers.isEmpty()) {
            Order buyOrder = buyers.peek();
            Order sellOrder = sellers.peek();

            // Buy Price >= Sell Price required
            if (buyOrder.getPrice().compareTo(sellOrder.getPrice()) < 0) {
                break;
            }

            // Self-Trade Prevention
            if (buyOrder.getInvestorId().equalsIgnoreCase(sellOrder.getInvestorId())) {
                if (buyOrder.getCreatedAt().isBefore(sellOrder.getCreatedAt())) {
                    sellOrder.cancel();
                    sellers.poll();
                } else {
                    buyOrder.cancel();
                    buyers.poll();
                }
                continue;
            }

            int matchQuantity = Math.min(buyOrder.getRemainingQuantity(), sellOrder.getRemainingQuantity());
            BigDecimal tradePrice = sellOrder.getPrice(); // Resting seller price
            BigDecimal totalAmount = tradePrice.multiply(new BigDecimal(matchQuantity)).setScale(2, RoundingMode.HALF_UP);

            Investor buyer = userService.getInvestor(buyOrder.getInvestorId());
            Investor seller = userService.getInvestor(sellOrder.getInvestorId());

            if (buyer.getWallet().getBalance().compareTo(totalAmount) < 0) {
                buyOrder.cancel();
                buyers.poll();
                continue;
            }

            if (seller.getPortfolio().getQuantity(symbol) < matchQuantity) {
                sellOrder.cancel();
                sellers.poll();
                continue;
            }

            // Execute transfers
            buyer.getWallet().withdraw(totalAmount);
            seller.getWallet().deposit(totalAmount);

            seller.getPortfolio().removeStock(symbol, matchQuantity);
            buyer.getPortfolio().addStock(stockService.getStock(symbol), matchQuantity, tradePrice);

            buyOrder.fill(matchQuantity);
            sellOrder.fill(matchQuantity);

            String tradeId = IdGenerator.nextTradeId();
            Trade trade = new Trade(tradeId, buyOrder.getOrderId(), sellOrder.getOrderId(),
                    buyer.getUserId(), seller.getUserId(), symbol, matchQuantity, tradePrice);
            trades.add(trade);

            transactionService.recordTransaction(buyer.getUserId(), TransactionType.BUY, symbol, matchQuantity, totalAmount);
            transactionService.recordTransaction(seller.getUserId(), TransactionType.SELL, symbol, matchQuantity, totalAmount);

            stockService.updateStockPrice(symbol, tradePrice);

            if (buyOrder.getStatus() == OrderStatus.COMPLETED) {
                buyers.poll();
            }
            if (sellOrder.getStatus() == OrderStatus.COMPLETED) {
                sellers.poll();
            }
        }
    }

    public synchronized void cancelOrder(String investorId, String orderId) {
        Order targetOrder = null;
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (o.getOrderId().equalsIgnoreCase(orderId) && o.getInvestorId().equalsIgnoreCase(investorId)) {
                targetOrder = o;
                break;
            }
        }

        if (targetOrder == null) {
            throw new InvalidOrderException("Order not found or unauthorized: " + orderId);
        }

        if (!targetOrder.isOpen()) {
            throw new InvalidOrderException("Order " + orderId + " is already " + targetOrder.getStatus());
        }

        targetOrder.cancel();
        String sym = targetOrder.getStockSymbol();
        if (targetOrder.getOrderType() == OrderType.BUY) {
            getBuyQueue(sym).remove(targetOrder);
        } else {
            getSellQueue(sym).remove(targetOrder);
        }
    }

    public synchronized List<Order> getOrdersByInvestor(String investorId) {
        List<Order> result = new ArrayList<Order>();
        for (int i = 0; i < allOrders.size(); i++) {
            Order o = allOrders.get(i);
            if (o.getInvestorId().equalsIgnoreCase(investorId)) {
                result.add(o);
            }
        }
        return result;
    }

    public synchronized List<Order> getAllOrders() {
        return Collections.unmodifiableList(allOrders);
    }

    public synchronized List<Trade> getAllTrades() {
        return Collections.unmodifiableList(trades);
    }

    public void displayOrderBook(String symbol) {
        Stock stock = stockService.getStock(symbol);
        PriorityQueue<Order> buyers = getBuyQueue(symbol);
        PriorityQueue<Order> sellers = getSellQueue(symbol);

        System.out.println("\n=========================================================================================");
        System.out.println("                         ORDER BOOK: " + stock.getSymbol() + " (" + stock.getCompanyName() + ")");
        System.out.printf(" Current Market Price: ₹%.2f | Exchange: %s\n", stock.getPrice(), stock.getExchange());
        System.out.println("=========================================================================================");
        System.out.printf("%-15s %-10s %-12s | %-12s %-10s %-15s\n",
                "BUY ORDERS (ID)", "QTY", "PRICE", "PRICE", "QTY", "SELL ORDERS (ID)");
        System.out.println("-----------------------------------------------------------------------------------------");

        List<Order> buyList = new ArrayList<Order>(buyers);
        List<Order> sellList = new ArrayList<Order>(sellers);

        Collections.sort(buyList, new Comparator<Order>() {
            @Override
            public int compare(Order o1, Order o2) {
                return o2.getPrice().compareTo(o1.getPrice());
            }
        });

        Collections.sort(sellList, new Comparator<Order>() {
            @Override
            public int compare(Order o1, Order o2) {
                return o1.getPrice().compareTo(o2.getPrice());
            }
        });

        int maxRows = Math.max(buyList.size(), sellList.size());
        if (maxRows == 0) {
            System.out.println("                        No open orders currently in book.");
        } else {
            for (int i = 0; i < maxRows; i++) {
                String buyPart = (i < buyList.size()) ?
                        String.format("%-15s %-10d ₹%-11.2f", buyList.get(i).getOrderId(), buyList.get(i).getRemainingQuantity(), buyList.get(i).getPrice()) :
                        String.format("%-15s %-10s %-12s", "-", "-", "-");

                String sellPart = (i < sellList.size()) ?
                        String.format("₹%-11.2f %-10d %-15s", sellList.get(i).getPrice(), sellList.get(i).getRemainingQuantity(), sellList.get(i).getOrderId()) :
                        String.format("%-12s %-10s %-15s", "-", "-", "-");

                System.out.println(buyPart + " | " + sellPart);
            }
        }
        System.out.println("=========================================================================================\n");
    }

    public void displayCompletedTrades() {
        System.out.println("\n==================================================================================================");
        System.out.println("                               EXECUTED TRADES AUDIT LOG");
        System.out.println("==================================================================================================");
        System.out.printf("%-10s %-10s %-10s %-10s %-10s %-10s %-8s %-12s %-20s\n",
                "TRADE ID", "BUY ORD", "SELL ORD", "BUYER", "SELLER", "SYMBOL", "QTY", "PRICE", "EXEC TIME");
        System.out.println("--------------------------------------------------------------------------------------------------");

        if (trades.isEmpty()) {
            System.out.println("No trades executed yet.");
        } else {
            for (int i = 0; i < trades.size(); i++) {
                Trade t = trades.get(i);
                System.out.printf("%-10s %-10s %-10s %-10s %-10s %-10s %-8d ₹%-11.2f %-20s\n",
                        t.getTradeId(),
                        t.getBuyOrderId(),
                        t.getSellOrderId(),
                        t.getBuyerId(),
                        t.getSellerId(),
                        t.getStockSymbol(),
                        t.getQuantity(),
                        t.getPrice(),
                        DateUtil.format(t.getTradeTime()));
            }
        }
        System.out.println("==================================================================================================\n");
    }
}
