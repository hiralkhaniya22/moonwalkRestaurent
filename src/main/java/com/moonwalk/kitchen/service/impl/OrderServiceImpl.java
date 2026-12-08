package com.moonwalk.kitchen.service.impl;

import com.moonwalk.kitchen.domain.CustomerOrder;
import com.moonwalk.kitchen.domain.Dish;
import com.moonwalk.kitchen.domain.EstimationLog;
import com.moonwalk.kitchen.domain.OrderItem;
import com.moonwalk.kitchen.domain.OrderStatus;
import com.moonwalk.kitchen.domain.Restaurant;
import com.moonwalk.kitchen.dto.EstimationLogResponse;
import com.moonwalk.kitchen.dto.OrderResponse;
import com.moonwalk.kitchen.dto.PlaceOrderRequest;
import com.moonwalk.kitchen.exception.ConflictException;
import com.moonwalk.kitchen.exception.InvalidRequestException;
import com.moonwalk.kitchen.exception.NotFoundException;
import com.moonwalk.kitchen.repository.CustomerOrderRepository;
import com.moonwalk.kitchen.repository.DishRepository;
import com.moonwalk.kitchen.repository.EstimationLogRepository;
import com.moonwalk.kitchen.repository.RestaurantRepository;
import com.moonwalk.kitchen.service.EstimationService;
import com.moonwalk.kitchen.service.OrderService;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Default implementation of {@link OrderService}. */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private EstimationLogRepository logRepository;

    @Autowired
    private EstimationService estimationService;

    @Autowired
    private Clock clock;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long restaurantId, PlaceOrderRequest request) {
        // Step 1: Lock the restaurant row so two simultaneous orders don't read the same queue
        Restaurant restaurant = restaurantRepository.findByIdForUpdate(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant " + restaurantId + " not found"));

        // Step 2: Load all requested dishes and verify they belong to this restaurant
        Map<Long, Dish> dishMap = loadDishesForRestaurant(restaurantId, request.getItems());

        // Step 3: Create and save the order (status = QUEUED) with per-restaurant order number
        int nextOrderNumber = orderRepository.findMaxOrderNumberByRestaurantId(restaurantId) + 1;
        Instant now = clock.instant();
        CustomerOrder order = new CustomerOrder(restaurant, nextOrderNumber, now);
        for (PlaceOrderRequest.ItemRequest item : request.getItems()) {
            Dish dish = dishMap.get(item.getDishId());
            if (dish == null) {
                throw new InvalidRequestException(
                        "Dish " + item.getDishId() + " does not exist in restaurant " + restaurantId);
            }
            order.addItem(dish, item.getQuantity());
        }
        orderRepository.save(order);

        // Step 4: Calculate estimated ready time and save an audit log entry
        EstimationService.Estimate estimate = estimationService.estimate(restaurant, order.getId(), now);
        order.setEstimatedReadyAt(estimate.getReadyAt());

        long estimatedSeconds = Duration.between(now, estimate.getReadyAt()).getSeconds();
        EstimationLog logEntry = new EstimationLog(
                order.getId(),
                restaurantId,
                now,
                estimate.getAlgorithm(),
                estimatedSeconds,
                order.getStatus(),
                estimate.getQueueLength());
        logRepository.save(logEntry);

        return toResponse(order, now);
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus newStatus) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> orderNotFound(orderId));

        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new ConflictException(
                    "Order " + orderId + " cannot change from " + order.getStatus() + " to " + newStatus);
        }

        Instant now = clock.instant();
        order.setStatus(newStatus);

        // If order is finished (READY or CANCELLED), record how long it actually took
        if (!newStatus.isActive()) {
            order.setCompletedAt(now);
            long elapsedSeconds = Duration.between(order.getCreatedAt(), now).getSeconds();
            List<EstimationLog> logs = logRepository.findByOrderId(orderId);
            for (EstimationLog log : logs) {
                log.close(elapsedSeconds, newStatus);
            }
        }
        return toResponse(order, now);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> orderNotFound(orderId));
        return toResponse(order, clock.instant());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listByRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new NotFoundException("Restaurant " + restaurantId + " not found");
        }
        Instant now = clock.instant();
        List<CustomerOrder> orders = orderRepository.findByRestaurantIdOrderByCreatedAtDescIdDesc(restaurantId);
        List<OrderResponse> responses = new ArrayList<>();
        for (CustomerOrder order : orders) {
            responses.add(toResponse(order, now));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstimationLogResponse> getEstimations(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw orderNotFound(orderId);
        }
        return logRepository.findEstimationsByOrderIdOrderByLoggedAtAscIdAsc(orderId);
    }

    private Map<Long, Dish> loadDishesForRestaurant(Long restaurantId, List<PlaceOrderRequest.ItemRequest> items) {
        Set<Long> dishIds = new HashSet<>();
        for (PlaceOrderRequest.ItemRequest item : items) {
            dishIds.add(item.getDishId());
        }
        Map<Long, Dish> dishMap = new HashMap<>();
        for (Dish dish : dishRepository.findByIdInAndRestaurantId(dishIds, restaurantId)) {
            dishMap.put(dish.getId(), dish);
        }
        return dishMap;
    }

    private OrderResponse toResponse(CustomerOrder order, Instant now) {
        long remainingSeconds = 0;
        if (order.getStatus().isActive() && order.getEstimatedReadyAt() != null) {
            remainingSeconds = Math.max(0, Duration.between(now, order.getEstimatedReadyAt()).getSeconds());
        }
        List<OrderResponse.ItemView> itemViews = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            itemViews.add(new OrderResponse.ItemView(
                    item.getDish().getId(),
                    item.getDish().getName(),
                    item.getQuantity()));
        }
        int orderNumber = order.getOrderNumber() != null
                ? order.getOrderNumber()
                : order.getId().intValue();
        return new OrderResponse(
                order.getId(),
                orderNumber,
                order.getRestaurant().getId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getEstimatedReadyAt(),
                remainingSeconds,
                order.getCompletedAt(),
                itemViews);
    }

    private static NotFoundException orderNotFound(Long orderId) {
        return new NotFoundException("Order " + orderId + " not found");
    }
}
