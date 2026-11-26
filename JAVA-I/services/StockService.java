package services;

import exception.StockNotFoundException;
import model.Stock;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class StockService {
    private final Map<String, Stock> stockCatalog = new HashMap<>();

    public StockService() {
        loadSampleStocks();
    }

    private void loadSampleStocks() {
        addStock(new Stock("RELIANCE", "Reliance Industries Ltd", "NSE", new BigDecimal("1400.00"), new BigDecimal("1385.00")));
        addStock(new Stock("TCS", "Tata Consultancy Services Ltd", "NSE", new BigDecimal("3200.00"), new BigDecimal("3180.00")));
        addStock(new Stock("INFY", "Infosys Technologies Ltd", "NSE", new BigDecimal("1500.00"), new BigDecimal("1515.00")));
        addStock(new Stock("HDFCBANK", "HDFC Bank Ltd", "NSE", new BigDecimal("1700.00"), new BigDecimal("1690.00")));
        addStock(new Stock("ITC", "ITC Limited", "BSE", new BigDecimal("450.00"), new BigDecimal("448.00")));
        addStock(new Stock("TATAMOTORS", "Tata Motors Limited", "NSE", new BigDecimal("780.00"), new BigDecimal("775.00")));
        addStock(new Stock("SBIN", "State Bank of India", "NSE", new BigDecimal("820.00"), new BigDecimal("815.00")));
    }

    public synchronized void addStock(Stock stock) {
        stockCatalog.put(stock.getSymbol().toUpperCase(), stock);
    }

    public synchronized Stock getStock(String symbol) {
        Stock stock = stockCatalog.get(symbol.toUpperCase());
        if (stock == null) {
            throw new StockNotFoundException("Stock with symbol '" + symbol + "' not found in catalog.");
        }
        return stock;
    }

    public synchronized boolean hasStock(String symbol) {
        return stockCatalog.containsKey(symbol.toUpperCase());
    }

    public synchronized Collection<Stock> getAllStocks() {
        return Collections.unmodifiableCollection(stockCatalog.values());
    }

    public synchronized void updateStockPrice(String symbol, BigDecimal newPrice) {
        Stock stock = getStock(symbol);
        stock.setPrice(newPrice);
    }
}
