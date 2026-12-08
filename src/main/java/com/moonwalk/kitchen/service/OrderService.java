package com.moonwalk.kitchen.service;

import com.moonwalk.kitchen.domain.OrderStatus;
import com.moonwalk.kitchen.dto.EstimationLogResponse;
import com.moonwalk.kitchen.dto.OrderResponse;
import com.moonwalk.kitchen.dto.PlaceOrderRequest;
import java.util.List;

/** Handles placing orders, updating order status, and reading countdown estimates. */
public interface OrderService {

    OrderResponse placeOrder(Long restaurantId, PlaceOrderRequest request);

    OrderResponse updateStatus(Long orderId, OrderStatus newStatus);

    OrderResponse getOrder(Long orderId);

    List<OrderResponse> listByRestaurant(Long restaurantId);

    List<EstimationLogResponse> getEstimations(Long orderId);
}
