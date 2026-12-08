package com.moonwalk.kitchen.dto;

import com.moonwalk.kitchen.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateStatusRequest {

    @NotNull
    private OrderStatus status;
}
