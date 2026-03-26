package com.exchange.task;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderHistory {

    private final String userId;
    private final BigDecimal amount;
    private final LocalDateTime orderDate;

    public OrderHistory(String userId, BigDecimal amount, LocalDateTime orderDate) {
        this.userId = userId;
        this.amount = amount;
        this.orderDate = orderDate;
    }


    public String getUserId() {
        return userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }
}
