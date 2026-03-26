package com.exchange.task;

import java.math.BigDecimal;

public class UserAccount {
    private final String userId;
    private final boolean active;
    private final BigDecimal availableUsdtBalance;
    private final BigDecimal dailyLimit;

    public UserAccount(String userId, boolean active, BigDecimal availableUsdtBalance, BigDecimal dailyLimit) {
        this.userId = userId;
        this.active = active;
        this.availableUsdtBalance = availableUsdtBalance;
        this.dailyLimit = dailyLimit;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isActive() {
        return active;
    }

    public BigDecimal getAvailableUsdtBalance() {
        return availableUsdtBalance;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }
}
