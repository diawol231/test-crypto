package com.exchange.task;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryService {

    private List<OrderHistory> orderHistoryList = new ArrayList<>();

    void addOrderHistory(OrderHistory orderHistory) {
        orderHistoryList.add(orderHistory);
    }

    public BigDecimal findRemainingDailyLimitByUserId(UserAccount userAccount) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        
        BigDecimal usedTodayLimit = orderHistoryList.stream()
                .filter(orderHistory -> orderHistory.getUserId().equals(userAccount.getUserId()))
                .filter(orderHistory -> !orderHistory.getOrderDate().isBefore(todayStart))
                .map(OrderHistory::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return userAccount.getDailyLimit().subtract(usedTodayLimit);
    }
}
