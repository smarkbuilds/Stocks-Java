package model;

import enums.OrderStatus;
import enums.OrderType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order implements Comparable<Order> {
    private String orderId;
    private String investorId;
    private String stockSymbol;
    private OrderType orderType;
    private int quantity;
    private int remainingQuantity;
    private BigDecimal price;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order(String orderId, String investorId, String stockSymbol, OrderType orderType, int quantity, BigDecimal price) {
        this.orderId = orderId;
        this.investorId = investorId;
        this.stockSymbol = stockSymbol;
        this.orderType = orderType;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.price = price;
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getInvestorId() {
        return investorId;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void fill(int filledQuantity) {
        this.remainingQuantity -= filledQuantity;
        if (this.remainingQuantity <= 0) {
            this.status = OrderStatus.COMPLETED;
            this.remainingQuantity = 0;
        } else {
            this.status = OrderStatus.PARTIALLY_FILLED;
        }
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    public boolean isOpen() {
        return this.status == OrderStatus.PENDING || this.status == OrderStatus.PARTIALLY_FILLED;
    }

    // Natural ordering for Lecture 23-25 (Comparable interface)
    @Override
    public int compareTo(Order other) {
        return this.createdAt.compareTo(other.createdAt);
    }
}
