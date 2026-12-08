package com.moonwalk.kitchen.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateStrategyRequest {

    @NotBlank
    private String strategy;
}
