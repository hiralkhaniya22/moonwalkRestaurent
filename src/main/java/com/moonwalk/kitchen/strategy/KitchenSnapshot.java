package com.moonwalk.kitchen.strategy;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** A photo of the kitchen at one moment. */
@Getter
@AllArgsConstructor
public class KitchenSnapshot {

    private final Instant now;

    /** stationId -> how many dishes the station can cook at the same time. */
    private final Map<Long, Integer> stationCapacity;

    /** All OTHER orders that are still in the kitchen. */
    // order in queued
    private final List<OrderWork> backlog;

    /** Number of slots in the whole kitchen. */

    public int totalCapacity() {
        int total = 0;
        for (int capacity : stationCapacity.values()) {
            total += capacity;
        }
        return total;
    }
}
