package com.exchange.task;

import java.math.BigDecimal;

public class OrderValidationService {
    private final OrderHistoryService orderHistoryService;

    public OrderValidationService(OrderHistoryService orderHistoryService) {
        this.orderHistoryService = orderHistoryService;
    }

    public OrderValidationResult validateBuyOrder(UserAccount account, OrderRequest request) {
        if (account == null || request == null) {
            return OrderValidationResult.fail("account or request is null");
        }

        if (account.getUserId() == null || request.getUserId() == null) {
            return OrderValidationResult.fail("user is null or empty");
        }

        if (!account.isActive()) {
            return OrderValidationResult.fail("account is not active");
        }

        if (!account.getUserId().equals(request.getUserId())) {
            return OrderValidationResult.fail("user mismatch");
        }

        //TODO проверить на валидность существующей пары
        if (request.getSymbol() == null || request.getSymbol().isBlank()) {
            return OrderValidationResult.fail("symbol is blank");
        }

        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            return OrderValidationResult.fail("quantity must be positive");
        }

        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return OrderValidationResult.fail("price must be positive");
        }

        BigDecimal notional = request.getPrice().multiply(request.getQuantity());

        if (notional.compareTo(account.getAvailableUsdtBalance()) > 0) {
            return OrderValidationResult.fail("insufficient balance");
        }

        BigDecimal remainingAmount = orderHistoryService.findRemainingDailyLimitByUserId(account);
        if (notional.compareTo(remainingAmount) > 0) {
            return OrderValidationResult.fail("daily limit exceeded");
        }

        return OrderValidationResult.ok();
    }


}
