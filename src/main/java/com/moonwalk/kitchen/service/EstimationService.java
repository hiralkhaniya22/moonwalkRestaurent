package com.moonwalk.kitchen.service;

import com.moonwalk.kitchen.domain.Restaurant;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Calculates when an order will be ready. */
public interface EstimationService {

    String FALLBACK = "FALLBACK";

    @Getter
    @AllArgsConstructor
    class Estimate {
        private final Instant readyAt;
        private final String algorithm;
        private final int queueLength;
    }

    Estimate estimate(Restaurant restaurant, long orderId, Instant now);
}
