package com.exchange.task;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderValidationServiceTest {

    private final OrderValidationService service = new OrderValidationService();

    @Test
    void shouldValidateCorrectLimitOrder() {
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );

        OrderValidationResult result = service.validateBuyOrder(account, request);

        assertTrue(result.isValid());
    }
}
