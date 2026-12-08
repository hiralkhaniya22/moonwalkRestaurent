package com.moonwalk.kitchen.dto;

import com.moonwalk.kitchen.domain.OrderStatus;
import java.time.Instant;

/**
 * One saved estimation, as JSON.
 * This is an interface projection: the method names match the fields of the EstimationLog entity,
 * so Spring Data fills it automatically and the repository can return it directly.
 */
public interface EstimationLogResponse {

    Long getId();

    Long getOrderId();

    Instant getLoggedAt();

    String getAlgorithm();

    long getEstimatedSeconds();

    Long getElapsedSeconds();

    OrderStatus getStatus();

    int getQueueLength();
}
