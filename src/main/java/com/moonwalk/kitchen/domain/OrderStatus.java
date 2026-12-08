package com.moonwalk.kitchen.domain;

import java.util.List;

/**
 * Life cycle of an order:  QUEUED -> PREPARING -> READY, with CANCELLED possible before READY.
 */
public enum OrderStatus {
    QUEUED, PREPARING, READY, CANCELLED;

    /** Orders in these states still occupy kitchen resources (they form the "backlog"). */
    public static final List<OrderStatus> ACTIVE = List.of(QUEUED, PREPARING);

    public boolean isActive() {
        return this == QUEUED || this == PREPARING;
    }

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case QUEUED -> next == PREPARING || next == CANCELLED;
            case PREPARING -> next == READY || next == CANCELLED;
            case READY, CANCELLED -> false;
        };
    }
}
