package com.moonwalk.kitchen.api;

import com.moonwalk.kitchen.dto.EstimationLogResponse;
import com.moonwalk.kitchen.dto.OrderResponse;
import com.moonwalk.kitchen.dto.PlaceOrderRequest;
import com.moonwalk.kitchen.dto.UpdateStatusRequest;
import com.moonwalk.kitchen.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /** Customer places an order and receives the countdown end time. */
    @PostMapping("/restaurants/{restaurantId}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@PathVariable Long restaurantId, @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(restaurantId, request);
    }

    /** Returns all orders for a restaurant (newest first) for the Kitchen / Admin board. */
    @GetMapping("/restaurants/{restaurantId}/orders")
    public List<OrderResponse> listByRestaurant(@PathVariable Long restaurantId) {
        return orderService.listByRestaurant(restaurantId);
    }

    /** Returns the current estimate and remaining seconds for one order. */
    @GetMapping("/orders/{orderId}")
    public OrderResponse get(@PathVariable Long orderId) {
        return orderService.getOrder(orderId);
    }

    /** Updates order status (PREPARING / READY / CANCELLED). */
    @PatchMapping("/orders/{orderId}/status")
    public OrderResponse updateStatus(@PathVariable Long orderId, @Valid @RequestBody UpdateStatusRequest request) {
        return orderService.updateStatus(orderId, request.getStatus());
    }

    /** Returns all estimation log records for an order. */
    @GetMapping("/orders/{orderId}/estimations")
    public List<EstimationLogResponse> estimations(@PathVariable Long orderId) {
        return orderService.getEstimations(orderId);
    }
}
