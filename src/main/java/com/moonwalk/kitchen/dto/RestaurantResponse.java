package com.moonwalk.kitchen.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** A restaurant with its stations and menu, as JSON. RestaurantService fills it. */
@Getter
@AllArgsConstructor
public class RestaurantResponse {

    private final Long id;
    private final String name;
    private final String strategy;
    private final int defaultPrepSeconds;
    private final List<StationView> stations;
    private final List<DishView> dishes;

    @Getter
    @AllArgsConstructor
    public static class StationView {
        private final Long id;
        private final String name;
        private final int capacity;
    }

    @Getter
    @AllArgsConstructor
    public static class DishView {
        private final Long id;
        private final String name;
        private final List<StepView> steps;
    }

    @Getter
    @AllArgsConstructor
    public static class StepView {
        private final String station;
        private final int durationSeconds;
    }
}
