package com.moonwalk.kitchen.strategy;

import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * Simple estimation: adds up total cooking seconds of all earlier orders + our order,
 * then divides by total kitchen slots. Never returns less than our slowest single dish.
 */
@Component
public class FifoStrategy implements EstimationStrategy {

    public static final String NAME = "FIFO";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public Instant estimateReadyAt(KitchenSnapshot snapshot, OrderWork order) {
        // Step 1: Add work of our order + all orders that arrived before us
        long totalWorkSeconds = order.totalWorkSeconds();
        for (OrderWork other : snapshot.getBacklog()) {
            if (OrderWork.ARRIVAL_ORDER.compare(other, order) < 0) {
                totalWorkSeconds += other.totalWorkSeconds();
            }
        }

        // Step 2: Divide total work across all available slots (round up)
        long totalSlots = Math.max(1, snapshot.totalCapacity());
        long waitSeconds = (totalWorkSeconds + totalSlots - 1) / totalSlots;

        // Step 3: Order cannot finish faster than its own slowest dish
        long finalSeconds = Math.max(waitSeconds, order.criticalPathSeconds());
        return snapshot.getNow().plusSeconds(finalSeconds);
    }
}
