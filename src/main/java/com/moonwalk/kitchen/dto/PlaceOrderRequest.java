package com.moonwalk.kitchen.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/** JSON sent by the customer when ordering: a list of (dish, quantity). */
@Data
@NoArgsConstructor
public class PlaceOrderRequest {

    @NotEmpty
    private List<@Valid ItemRequest> items;

    @Data
    @NoArgsConstructor
    public static class ItemRequest {

        @NotNull
        private Long dishId;

        @Min(1)
        @Max(50)
        private int quantity;
    }
}
