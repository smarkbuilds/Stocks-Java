package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Holding {
    private final Stock stock;
    private int quantity;
    private BigDecimal averagePrice;

    public Holding(Stock stock, int quantity, BigDecimal buyPrice) {
        if (stock == null) {
            throw new IllegalArgumentException("Stock cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (buyPrice == null || buyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Buy price must be greater than zero.");
        }
        this.stock = stock;
        this.quantity = quantity;
        this.averagePrice = buyPrice.setScale(4, RoundingMode.HALF_UP);
    }

    public Stock getStock() {
        return stock;
    }

    public synchronized int getQuantity() {
        return quantity;
    }

    public synchronized BigDecimal getAveragePrice() {
        return averagePrice;
    }

    public synchronized void addShares(int additionalQuantity, BigDecimal buyPrice) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Additional quantity must be positive.");
        }
        if (buyPrice == null || buyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Buy price must be positive.");
        }

        BigDecimal currentTotal = averagePrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal newAddition = buyPrice.multiply(BigDecimal.valueOf(additionalQuantity));
        int newTotalQuantity = quantity + additionalQuantity;

        this.averagePrice = currentTotal.add(newAddition).divide(BigDecimal.valueOf(newTotalQuantity), 4, RoundingMode.HALF_UP);
        this.quantity = newTotalQuantity;
    }

    public synchronized void reduceShares(int sharesToRemove) {
        if (sharesToRemove <= 0) {
            throw new IllegalArgumentException("Shares to remove must be positive.");
        }
        if (sharesToRemove > quantity) {
            throw new IllegalArgumentException("Cannot remove more shares than owned.");
        }
        this.quantity -= sharesToRemove;
    }

    public synchronized BigDecimal getInvestedValue() {
        return averagePrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized BigDecimal getCurrentValue() {
        return stock.getPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized BigDecimal getProfitLoss() {
        return getCurrentValue().subtract(getInvestedValue()).setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized BigDecimal getProfitLossPercentage() {
        BigDecimal invested = getInvestedValue();
        if (invested.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getProfitLoss().divide(invested, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
    }
}
