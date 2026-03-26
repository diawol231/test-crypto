package com.exchange.task;

public class OrderValidationResult {
    private final boolean valid;
    private final String message;

    private OrderValidationResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    public static OrderValidationResult ok() {
        return new OrderValidationResult(true, "OK");
    }

    public static OrderValidationResult fail(String message) {
        return new OrderValidationResult(false, message);
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }
}
