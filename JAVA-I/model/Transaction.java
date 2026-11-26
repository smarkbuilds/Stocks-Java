package model;

import enums.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Transaction {
    private final String transactionId;
    private final String investorId;
    private final TransactionType type;
    private final String stockSymbol;
    private final int quantity;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;

    public Transaction(String transactionId, String investorId, TransactionType type, String stockSymbol, int quantity, BigDecimal amount) {
        this.transactionId = transactionId;
        this.investorId = investorId;
        this.type = type;
        this.stockSymbol = (stockSymbol != null) ? stockSymbol : "-";
        this.quantity = quantity;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.timestamp = LocalDateTime.now();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getInvestorId() {
        return investorId;
    }

    public TransactionType getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
