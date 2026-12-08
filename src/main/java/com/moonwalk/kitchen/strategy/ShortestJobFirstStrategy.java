package com.moonwalk.kitchen.strategy;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Cooks smaller orders first to reduce average wait time.
 * Uses aging (cookingTime - waitedTime) so big orders that waited long are not starved.
 */
@Component
public class ShortestJobFirstStrategy implements EstimationStrategy {

    public static final String NAME = "SHORTEST_JOB_FIRST";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public Instant estimateReadyAt(KitchenSnapshot snapshot, OrderWork order) {
        Instant now = snapshot.getNow();

        // Step 1: Put all waiting orders + our order into one list
        List<OrderWork> queue = new ArrayList<>(snapshot.getBacklog());
        queue.add(order);

        // Step 2: Sort by priority score (smaller score cooks first)
        queue.sort(new Comparator<OrderWork>() {
            @Override
            public int compare(OrderWork a, OrderWork b) {
                long scoreA = priorityScore(a, now);
                long scoreB = priorityScore(b, now);
                int scoreCompare = Long.compare(scoreA, scoreB);
                if (scoreCompare != 0) {
                    return scoreCompare;
                }
                return OrderWork.ARRIVAL_ORDER.compare(a, b);
            }
        });

        // Step 3: Simulate in that order until our order finishes
        KitchenSimulator simulator = new KitchenSimulator(now, snapshot.getStationCapacity());
        for (OrderWork next : queue) {
            Instant readyAt = simulator.schedule(next);
            if (next.getOrderId() == order.getOrderId()) {
                return readyAt;
            }
        }

        throw new IllegalStateException("Order " + order.getOrderId() + " is missing from its own queue");
    }

    /** Priority = cooking seconds minus seconds already waited (smaller = higher priority). */
    private static long priorityScore(OrderWork work, Instant now) {
        long waitedSeconds = Math.max(0, Duration.between(work.getCreatedAt(), now).getSeconds());
        return work.totalWorkSeconds() - waitedSeconds;
    }
}
