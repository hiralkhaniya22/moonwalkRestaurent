package com.moonwalk.kitchen.service.impl;

import com.moonwalk.kitchen.domain.OrderStatus;
import com.moonwalk.kitchen.domain.Restaurant;
import com.moonwalk.kitchen.domain.Station;
import com.moonwalk.kitchen.repository.ActiveItemRow;
import com.moonwalk.kitchen.repository.CustomerOrderRepository;
import com.moonwalk.kitchen.repository.DishStepRepository;
import com.moonwalk.kitchen.repository.DishStepRow;
import com.moonwalk.kitchen.repository.StationRepository;
import com.moonwalk.kitchen.service.EstimationService;
import com.moonwalk.kitchen.strategy.EstimationStrategy;
import com.moonwalk.kitchen.strategy.KitchenSnapshot;
import com.moonwalk.kitchen.strategy.OrderWork;
import com.moonwalk.kitchen.strategy.StepWork;
import com.moonwalk.kitchen.strategy.StrategyRegistry;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link EstimationService}.
 * Calculates when an order will be ready.
 * Step 1: Load station capacities from DB.
 * Step 2: Load all active orders (QUEUED / PREPARING) from DB.
 * Step 3: Separate the new order from the waiting orders (backlog).
 * Step 4: Run the restaurant's strategy (or use default time if it fails).
 */
@Service
public class EstimationServiceImpl implements EstimationService {

    private static final Logger log = LoggerFactory.getLogger(EstimationServiceImpl.class);

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private DishStepRepository dishStepRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private StrategyRegistry registry;

    @Override
    public Estimate estimate(Restaurant restaurant, long orderId, Instant now) {
        // Step 1: Get each station's capacity (e.g. grill -> 2, fryer -> 1)
        Map<Long, Integer> stationCapacity = loadStationCapacity(restaurant.getId());

        // Step 2: Get all active orders currently in the kitchen
        List<OrderWork> activeOrders = loadActiveOrders(restaurant.getId());

        // Step 3: Separate our new order from the other waiting orders
        OrderWork newOrder = null;
        List<OrderWork> waitingOrders = new ArrayList<>();

        for (OrderWork order : activeOrders) {
            if (order.getOrderId() == orderId) {
                newOrder = order;
            } else {
                waitingOrders.add(order);
            }
        }

        if (newOrder == null) {
            throw new IllegalStateException("Order " + orderId + " is not active");
        }

        // Step 4: Run the restaurant's algorithm; if it fails, use default prep time
        try {
            EstimationStrategy strategy = registry.get(restaurant.getStrategyName());
            KitchenSnapshot snapshot = new KitchenSnapshot(now, stationCapacity, waitingOrders);
            Instant readyAt = strategy.estimateReadyAt(snapshot, newOrder);

            return new Estimate(readyAt, strategy.name(), waitingOrders.size());
        } catch (RuntimeException e) {
            log.error("Strategy {} failed for order {}, using default time",
                    restaurant.getStrategyName(), orderId, e);

            Instant fallbackTime = now.plusSeconds(restaurant.getDefaultPrepSeconds());
            return new Estimate(fallbackTime, FALLBACK, waitingOrders.size());
        }
    }

    private Map<Long, Integer> loadStationCapacity(Long restaurantId) {
        Map<Long, Integer> capacityMap = new HashMap<>();
        List<Station> stations = stationRepository.findByRestaurantId(restaurantId);

        for (Station station : stations) {
            capacityMap.put(station.getId(), station.getCapacity());
        }
        return capacityMap;
    }

    private List<OrderWork> loadActiveOrders(Long restaurantId) {
        // First load all dish recipes: dishId -> list of cooking steps
        Map<Long, List<StepWork>> recipeMap = loadRecipes(restaurantId);

        // Next load all active order items from DB (oldest order first)
        List<ActiveItemRow> itemRows = orderRepository.findItemRows(restaurantId, OrderStatus.ACTIVE);

        // Group items by orderId
        Map<Long, OrderWork> orderMap = new LinkedHashMap<>();
        for (ActiveItemRow row : itemRows) {
            List<StepWork> recipe = recipeMap.get(row.getDishId());
            if (recipe == null) {
                throw new IllegalStateException("Dish " + row.getDishId() + " has no recipe steps");
            }

            OrderWork order = orderMap.get(row.getOrderId());
            if (order == null) {
                order = new OrderWork(row.getOrderId(), row.getCreatedAt(), new ArrayList<>());
                orderMap.put(row.getOrderId(), order);
            }

            // If quantity is 2, add the dish 2 times so both can cook in parallel
            for (int i = 0; i < row.getQuantity(); i++) {
                order.getItems().add(recipe);
            }
        }

        return new ArrayList<>(orderMap.values());
    }

    private Map<Long, List<StepWork>> loadRecipes(Long restaurantId) {
        Map<Long, List<StepWork>> recipeMap = new HashMap<>();
        List<DishStepRow> stepRows = dishStepRepository.findRowsByRestaurant(restaurantId);

        for (DishStepRow row : stepRows) {
            List<StepWork> steps = recipeMap.get(row.getDishId());
            if (steps == null) {
                steps = new ArrayList<>();
                recipeMap.put(row.getDishId(), steps);
            }
            steps.add(new StepWork(row.getStationId(), row.getDurationSec()));
        }
        return recipeMap;
    }
}
