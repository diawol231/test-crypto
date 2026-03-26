package com.exchange.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderValidationServiceTest {

    private final OrderHistoryService orderHistoryService = new OrderHistoryService();
    private final OrderValidationService service = new OrderValidationService(orderHistoryService);

    @Test
    @DisplayName("Валидный ордер — успешная валидация")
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

    @Test
    @DisplayName("Null account или request — ошибка валидации")
    void shouldValidateIncorrectResultByNullAccountOrRequest() {
        UserAccount account = new UserAccount(null, false, null, null);

        OrderRequest request = new OrderRequest(null, null, null, null);

        OrderValidationResult result1 = service.validateBuyOrder(null, request);
        OrderValidationResult result2 = service.validateBuyOrder(account, null);

        assertFalse(result1.isValid());
        assertFalse(result2.isValid());
        assertEquals(result1.getMessage(), "account or request is null");
        assertEquals(result2.getMessage(), "account or request is null");
    }

    @Test
    @DisplayName("Null userId — ошибка валидации")
    void shouldValidateIncorrectResultByNullUserId() {
        UserAccount account = new UserAccount(
                null,
                true,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                null,
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );

        OrderValidationResult result = service.validateBuyOrder(account, request);

        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "user is null or empty");
    }

    @Test
    @DisplayName("Неактивный аккаунт — ошибка валидации")
    void shouldValidateIncorrectResultUserIsNotActive() {
        //given
        UserAccount account = new UserAccount(
                "user-1",
                false,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "account is not active");
    }

    @Test
    @DisplayName("Несовпадение userId — ошибка валидации")
    void shouldValidateIncorrectResultWithDifferentUserId() {
        //given
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-2",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "user mismatch");
    }

    @Test
    @DisplayName("Пустой symbol — ошибка валидации")
    void shouldValidateIncorrectResultWithEmptySymbol() {
        //given
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "symbol is blank");
    }

    @Test
    @DisplayName("Отрицательное quantity — ошибка валидации")
    void shouldValidateIncorrectResultWithNegativeQuantity() {
        //given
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
                new BigDecimal("-2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "quantity must be positive");
    }

    @Test
    @DisplayName("Отрицательный price — ошибка валидации")
    void shouldValidateIncorrectResultWithNegativePrice() {
        //given
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("-100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "price must be positive");
    }

    @Test
    @DisplayName("Недостаточный баланс — ошибка валидации")
    void shouldValidateIncorrectResultNonHasAvailableBalance() {
        //given
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("100"),
                new BigDecimal("5000")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "insufficient balance");
    }

    @Test
    @DisplayName("Превышение дневного лимита — ошибка валидации")
    void shouldValidateIncorrectResultNonHasAvailableDailyLimit() {
        //given
        orderHistoryService.addOrderHistory(new OrderHistory("user-1",  new BigDecimal("200"), LocalDateTime.now()));
        orderHistoryService.addOrderHistory(new OrderHistory("user-1",  new BigDecimal("200"), LocalDateTime.now()));
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("500")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertFalse(result.isValid());
        assertEquals(result.getMessage(), "daily limit exceeded");
    }

    @Test
    @DisplayName("Достаточный дневной лимит — успешная валидация")
    void shouldValidateCorrectResultHasAvailableDailyLimit() {
        //given
        orderHistoryService.addOrderHistory(new OrderHistory("user-1",  new BigDecimal("100"), LocalDateTime.now()));
        orderHistoryService.addOrderHistory(new OrderHistory("user-1",  new BigDecimal("200"), LocalDateTime.now()));
        orderHistoryService.addOrderHistory(new OrderHistory("user-2",  new BigDecimal("200"), LocalDateTime.now()));
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("500")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertTrue(result.isValid());
    }

    @Test
    @DisplayName("Ордер за пределами текущего дня — успешная валидация")
    void shouldValidateCorrectResultHasAvailableDailyLimitWithTomorrowOrder() {
        //given
        LocalDateTime tommorow = LocalDateTime.now().minusDays(1);
        orderHistoryService.addOrderHistory(new OrderHistory("user-1",  new BigDecimal("500"), tommorow));
        UserAccount account = new UserAccount(
                "user-1",
                true,
                new BigDecimal("1000"),
                new BigDecimal("500")
        );

        OrderRequest request = new OrderRequest(
                "user-1",
                "BTCUSDT",
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        //when
        OrderValidationResult result = service.validateBuyOrder(account, request);

        //then
        assertTrue(result.isValid());
    }

}
