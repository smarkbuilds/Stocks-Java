package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import exception.InsufficientStocksException;

public class Portfolio {
    // Lecture 20-22: HashMap collection
    private Map<String, Holding> holdings;

    public Portfolio() {
        this.holdings = new HashMap<String, Holding>();
    }

    public synchronized void addStock(Stock stock, int quantity, BigDecimal buyPrice) {
        String sym = stock.getSymbol().toUpperCase();
        if (holdings.containsKey(sym)) {
            Holding h = holdings.get(sym);
            h.addShares(quantity, buyPrice);
        } else {
            holdings.put(sym, new Holding(stock, quantity, buyPrice));
        }
    }

    public synchronized void removeStock(String symbol, int quantity) {
        String sym = symbol.toUpperCase();
        if (!holdings.containsKey(sym)) {
            throw new InsufficientStocksException("You do not own any shares of " + sym);
        }
        Holding h = holdings.get(sym);
        if (h.getQuantity() < quantity) {
            throw new InsufficientStocksException("Not enough shares. You have " + h.getQuantity() + " shares of " + sym);
        }

        h.reduceShares(quantity);
        if (h.getQuantity() == 0) {
            holdings.remove(sym);
        }
    }

    public synchronized int getQuantity(String symbol) {
        String sym = symbol.toUpperCase();
        if (holdings.containsKey(sym)) {
            return holdings.get(sym).getQuantity();
        }
        return 0;
    }

    public synchronized Holding getHolding(String symbol) {
        return holdings.get(symbol.toUpperCase());
    }

    public synchronized Collection<Holding> getAllHoldings() {
        return holdings.values();
    }

    // Demonstrating Iterator traversal (Lectures 20-22)
    public synchronized BigDecimal getTotalInvestedValue() {
        BigDecimal total = BigDecimal.ZERO;
        Iterator<Holding> it = holdings.values().iterator();
        while (it.hasNext()) {
            Holding h = it.next();
            total = total.add(h.getInvestedValue());
        }
        return total;
    }

    public synchronized BigDecimal getTotalCurrentValue() {
        BigDecimal total = BigDecimal.ZERO;
        Iterator<Holding> it = holdings.values().iterator();
        while (it.hasNext()) {
            Holding h = it.next();
            total = total.add(h.getCurrentValue());
        }
        return total;
    }

    public synchronized BigDecimal getTotalProfitLoss() {
        return getTotalCurrentValue().subtract(getTotalInvestedValue());
    }

    public synchronized boolean isEmpty() {
        return holdings.isEmpty();
    }
}
