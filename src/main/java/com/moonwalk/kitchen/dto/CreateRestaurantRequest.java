package com.moonwalk.kitchen.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JSON for adding a new restaurant: its stations, its menu (with recipes) and the algorithm to use.
 * No code change is needed to add a restaurant.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestaurantRequest {

    @NotBlank
    private String name;

    /** Optional. If empty, STATION_AWARE is used. */
    private String strategy;

    /** Optional. Time (seconds) shown when the algorithm fails. Default is 600. */
    @Min(1)
    private Integer defaultPrepSeconds;

    @NotEmpty
    private List<@Valid StationRequest> stations;

    @NotEmpty
    private List<@Valid DishRequest> dishes;

    /** One station, for example grill with capacity 2. */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StationRequest {

        @NotBlank
        private String name;

        @Min(1)
        private int capacity;
    }

    /** One menu item with its steps. */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DishRequest {

        @NotBlank
        private String name;

        @NotEmpty
        private List<@Valid StepRequest> steps;
    }

    /** One step of a recipe. {@code station} is the name of a station from the same request. */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepRequest {

        @NotBlank
        private String station;

        @Min(1)
        private int durationSeconds;
    }
}
