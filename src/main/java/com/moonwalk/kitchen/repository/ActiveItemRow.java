package com.moonwalk.kitchen.repository;

import java.time.Instant;

/**
 * One line (dish + quantity) of an order that is still in the kitchen.
 * The names must match the aliases in the query of CustomerOrderRepository.
 */
public interface ActiveItemRow {

    Long getOrderId();

    Instant getCreatedAt();

    Long getDishId();

    Integer getQuantity();
}
