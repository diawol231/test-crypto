package com.exchange.task;

import java.math.BigDecimal;

public class OrderRequest {
    private final String userId;
    private final String symbol;
    private final BigDecimal price;
    private final BigDecimal quantity;

    public OrderRequest(String userId, String symbol, BigDecimal price, BigDecimal quantity) {
        this.userId = userId;
        this.symbol = symbol;
        this.price = price;
        this.quantity = quantity;
    }

    public String getUserId() {
        return userId;
    }

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }
}
