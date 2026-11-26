package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Stock {
    private final String symbol;
    private final String companyName;
    private final String exchange;
    private BigDecimal price;
    private BigDecimal previousClose;

    public Stock(String symbol, String companyName, String exchange, BigDecimal price, BigDecimal previousClose) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Symbol cannot be empty.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.symbol = symbol.trim().toUpperCase();
        this.companyName = companyName;
        this.exchange = exchange;
        this.price = price.setScale(2, RoundingMode.HALF_UP);
        this.previousClose = (previousClose != null) ? previousClose.setScale(2, RoundingMode.HALF_UP) : this.price;
    }

    public Stock(String symbol, String companyName, BigDecimal price) {
        this(symbol, companyName, "NSE", price, price);
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getExchange() {
        return exchange;
    }

    public synchronized BigDecimal getPrice() {
        return price;
    }

    public synchronized void setPrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.previousClose = this.price;
        this.price = newPrice.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPreviousClose() {
        return previousClose;
    }

    public BigDecimal getChangeAmount() {
        return price.subtract(previousClose);
    }

    public BigDecimal getChangePercentage() {
        if (previousClose.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getChangeAmount()
                .divide(previousClose, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - ₹%.2f [%+.2f%%]", symbol, companyName, price, getChangePercentage());
    }
}
