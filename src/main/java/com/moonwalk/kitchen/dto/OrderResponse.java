package com.moonwalk.kitchen.dto;

import com.moonwalk.kitchen.domain.OrderStatus;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * JSON that the customer screen receives. It only holds data; OrderService fills it.
 * The browser counts down from {@code estimatedReadyAt} by itself and asks again now and then,
 * because the estimate can change.
 */
@Getter
@AllArgsConstructor
public class OrderResponse {

    private final Long orderId;
    private final int orderNumber;
    private final Long restaurantId;
    private final OrderStatus status;
    private final Instant createdAt;
    private final Instant estimatedReadyAt;
    private final long remainingSeconds;
    private final Instant completedAt;
    private final List<ItemView> items;

    @Getter
    @AllArgsConstructor
    public static class ItemView {
        private final Long dishId;
        private final String dishName;
        private final int quantity;
    }
}
