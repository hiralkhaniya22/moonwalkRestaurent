package com.moonwalk.kitchen.strategy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulates cooking orders on kitchen stations with gap-filling.
 * Each station has a list of slots (e.g. grill has 2 slots).
 * Each slot keeps a sorted list of booked time intervals (start -> end),
 * so a new step can fit into any free gap before a future booking.
 */
final class KitchenSimulator {

    private final Instant now;
    private final Map<Long, List<List<BookedSlot>>> stationSlots = new HashMap<>();

        KitchenSimulator(Instant now, Map<Long, Integer> stationCapacity) {
        this.now = now;

        for (Map.Entry<Long, Integer> entry : stationCapacity.entrySet()) {
            Long stationId = entry.getKey();
            int capacity = entry.getValue();
            if (capacity < 1) {
                throw new IllegalArgumentException("Station " + stationId + " has capacity " + capacity);
            }

            // Create 'capacity' empty booking lists for this station
            List<List<BookedSlot>> slots = new ArrayList<>();
            for (int i = 0; i < capacity; i++) {
                slots.add(new ArrayList<>());
            }
            stationSlots.put(stationId, slots);
        }
    }

    /** Schedules all dishes of an order and returns the time when the last dish finishes. */
    Instant schedule(OrderWork order) {
        Instant orderDoneTime = now;

        for (List<StepWork> dishSteps : order.getItems()) {
            Instant dishReadyTime = now;

            // Cook each step of the dish one after another
            for (StepWork step : dishSteps) {
                List<List<BookedSlot>> slots = stationSlots.get(step.getStationId());
                if (slots == null) {
                    throw new IllegalStateException(
                            "Order " + order.getOrderId() + " uses unknown station " + step.getStationId());
                }

                dishReadyTime = bookEarliestGap(slots, dishReadyTime, step.getDurationSec());
            }

            if (dishReadyTime.isAfter(orderDoneTime)) {
                orderDoneTime = dishReadyTime;
            }
        }

        return orderDoneTime;
    }

    /** Finds the slot that can finish this step earliest (including free gaps), books it, and returns end time. */
    private Instant bookEarliestGap(List<List<BookedSlot>> slots, Instant earliestStart, int durationSec) {
        int bestSlotIndex = 0;
        Instant bestStart = null;

        for (int i = 0; i < slots.size(); i++) {
            Instant candidateStart = findEarliestStartInSlot(slots.get(i), earliestStart, durationSec);
            if (bestStart == null || candidateStart.isBefore(bestStart)) {
                bestStart = candidateStart;
                bestSlotIndex = i;
            }
        }

        Instant bestEnd = bestStart.plusSeconds(durationSec);
        insertSorted(slots.get(bestSlotIndex), new BookedSlot(bestStart, bestEnd));
        return bestEnd;
    }

    /** Checks a single slot's sorted bookings and returns the earliest time a step of durationSec can start. */
    private Instant findEarliestStartInSlot(List<BookedSlot> bookings, Instant earliestStart, int durationSec) {
        Instant candidateStart = earliestStart;

        for (BookedSlot booked : bookings) {
            Instant candidateEnd = candidateStart.plusSeconds(durationSec);

            // If it finishes before or right when the next booking starts, it fits in this gap!
            if (!candidateEnd.isAfter(booked.start)) {
                return candidateStart;
            }

            // Otherwise, if it overlaps with this booking, push start after this booking ends
            if (candidateStart.isBefore(booked.end)) {
                candidateStart = booked.end;
            }
        }

        return candidateStart;
    }

    /** Keeps the slot's bookings sorted by start time. */
    private void insertSorted(List<BookedSlot> bookings, BookedSlot newSlot) {
        int index = 0;
        while (index < bookings.size() && bookings.get(index).start.isBefore(newSlot.start)) {
            index++;
        }
        bookings.add(index, newSlot);
    }

    private static class BookedSlot {
        private final Instant start;
        private final Instant end;

        BookedSlot(Instant start, Instant end) {
            this.start = start;
            this.end = end;
        }
    }
}
