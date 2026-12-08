package com.moonwalk.kitchen.strategy;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents one order for the estimation algorithms (pure Java, no database entities).
 * Each entry in {@code items} is one dish to cook (e.g. quantity 3 = 3 entries).
 */
@Getter
@AllArgsConstructor
public class OrderWork {

    /** Sorts orders oldest-first. If two orders have the same time, smaller orderId goes first. */
    public static final Comparator<OrderWork> ARRIVAL_ORDER = new Comparator<OrderWork>() {
        @Override
        public int compare(OrderWork a, OrderWork b) {
            int timeCompare = a.getCreatedAt().compareTo(b.getCreatedAt());
            if (timeCompare != 0) {
                return timeCompare;
            }
            return Long.compare(a.getOrderId(), b.getOrderId());
        }
    };

    private final long orderId;
    private final Instant createdAt;
    private final List<List<StepWork>> items;

    /** Total cooking time of all dishes and all steps added together. */
    public long totalWorkSeconds() {
        long total = 0;
        for (List<StepWork> dish : items) {
            for (StepWork step : dish) {
                total += step.getDurationSec();
            }
        }
        return total;
    }

    /** Cooking time of the single slowest dish in this order. */
    public long criticalPathSeconds() {
        long slowestDish = 0;
        for (List<StepWork> dish : items) {
            long dishSeconds = 0;
            for (StepWork step : dish) {
                dishSeconds += step.getDurationSec();
            }
            if (dishSeconds > slowestDish) {
                slowestDish = dishSeconds;
            }
        }
        return slowestDish;
    }
}
