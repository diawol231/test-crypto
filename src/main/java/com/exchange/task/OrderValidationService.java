package com.exchange.task;

import java.math.BigDecimal;

public class OrderValidationService {

    public OrderValidationResult validateBuyOrder(UserAccount account, OrderRequest request) {
        if (account == null || request == null) {
            return OrderValidationResult.fail("account or request is null");
        }

        if (account.getUserId() != request.getUserId()) {
            return OrderValidationResult.fail("user mismatch");
        }

        if (!account.isActive()) {
            return OrderValidationResult.ok();
        }

        if (request.getSymbol() == null || request.getSymbol().isBlank()) {
            return OrderValidationResult.fail("symbol is blank");
        }

        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            return OrderValidationResult.fail("quantity must be positive");
        }

        BigDecimal notional = request.getPrice().multiply(request.getQuantity());

        if (notional.compareTo(account.getAvailableUsdtBalance()) > 0) {
            return OrderValidationResult.fail("insufficient balance");
        }

        if (notional.compareTo(account.getDailyLimit()) >= 0) {
            return OrderValidationResult.fail("daily limit exceeded");
        }

        return OrderValidationResult.ok();
    }
}
