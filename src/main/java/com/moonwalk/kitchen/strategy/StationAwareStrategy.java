package com.moonwalk.kitchen.strategy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Most accurate strategy (default).
 * Plays all earlier orders on the kitchen stations first, then plays our order.
 */
@Component
public class StationAwareStrategy implements EstimationStrategy {

    public static final String NAME = "STATION_AWARE";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public Instant estimateReadyAt(KitchenSnapshot snapshot, OrderWork order) {
        // Step 1: Collect only orders that arrived before our order
        List<OrderWork> earlierOrders = new ArrayList<>();
        for (OrderWork other : snapshot.getBacklog()) {
            if (OrderWork.ARRIVAL_ORDER.compare(other, order) < 0) {
                earlierOrders.add(other);
            }
        }

        // Step 2: Sort them oldest-first
        earlierOrders.sort(OrderWork.ARRIVAL_ORDER);

        // Step 3: Simulate earlier orders first, then our order
        KitchenSimulator simulator = new KitchenSimulator(snapshot.getNow(), snapshot.getStationCapacity());
        for (OrderWork earlier : earlierOrders) {
            simulator.schedule(earlier);
        }
        return simulator.schedule(order);
    }
}
