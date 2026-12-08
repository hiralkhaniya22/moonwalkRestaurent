package com.moonwalk.kitchen.service.impl;

import com.moonwalk.kitchen.domain.Dish;
import com.moonwalk.kitchen.domain.DishStep;
import com.moonwalk.kitchen.domain.Restaurant;
import com.moonwalk.kitchen.domain.Station;
import com.moonwalk.kitchen.dto.CreateRestaurantRequest;
import com.moonwalk.kitchen.dto.RestaurantResponse;
import com.moonwalk.kitchen.exception.ConflictException;
import com.moonwalk.kitchen.exception.InvalidRequestException;
import com.moonwalk.kitchen.exception.NotFoundException;
import com.moonwalk.kitchen.repository.DishRepository;
import com.moonwalk.kitchen.repository.RestaurantRepository;
import com.moonwalk.kitchen.repository.StationRepository;
import com.moonwalk.kitchen.service.RestaurantService;
import com.moonwalk.kitchen.strategy.StationAwareStrategy;
import com.moonwalk.kitchen.strategy.StrategyRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Default implementation of {@link RestaurantService}. */
@Service
public class RestaurantServiceImpl implements RestaurantService {

    private static final int DEFAULT_PREP_SECONDS = 600;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private StrategyRegistry registry;

    @Override
    @Transactional
    public RestaurantResponse create(CreateRestaurantRequest request) {
        String strategy = request.getStrategy();
        if (strategy == null || strategy.isBlank()) {
            strategy = StationAwareStrategy.NAME;
        }
        strategy = strategy.trim();
        requireKnownStrategy(strategy);

        String name = request.getName().trim();
        if (restaurantRepository.existsByName(name)) {
            throw new ConflictException("A restaurant named '" + name + "' already exists");
        }

        int defaultPrep = DEFAULT_PREP_SECONDS;
        if (request.getDefaultPrepSeconds() != null) {
            defaultPrep = request.getDefaultPrepSeconds();
        }
        Restaurant restaurant = restaurantRepository.save(new Restaurant(name, strategy, defaultPrep));

        // Step 1: Save stations first so dishes can link to them by name
        Map<String, Station> stationsByName = new HashMap<>();
        for (CreateRestaurantRequest.StationRequest stationReq : request.getStations()) {
            if (stationsByName.containsKey(stationReq.getName())) {
                throw new InvalidRequestException("Station '" + stationReq.getName() + "' is listed twice");
            }
            Station station = new Station(restaurant, stationReq.getName(), stationReq.getCapacity());
            stationsByName.put(station.getName(), stationRepository.save(station));
        }

        // Step 2: Save each dish and its cooking steps
        for (CreateRestaurantRequest.DishRequest dishReq : request.getDishes()) {
            saveDish(restaurant, stationsByName, dishReq);
        }
        return toResponse(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> list() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        List<RestaurantResponse> responses = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            responses.add(toResponse(restaurant));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse get(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> notFound(id));
        return toResponse(restaurant);
    }

    @Override
    @Transactional
    public RestaurantResponse addDish(Long restaurantId, CreateRestaurantRequest.DishRequest dishRequest) {
        Restaurant restaurant = restaurantRepository.findByIdForUpdate(restaurantId)
                .orElseThrow(() -> notFound(restaurantId));

        Map<String, Station> stationsByName = new HashMap<>();
        for (Station station : stationRepository.findByRestaurantId(restaurantId)) {
            stationsByName.put(station.getName(), station);
        }
        saveDish(restaurant, stationsByName, dishRequest);
        return toResponse(restaurant);
    }

    @Override
    @Transactional
    public RestaurantResponse changeStrategy(Long id, String strategy) {
        requireKnownStrategy(strategy);
        Restaurant restaurant = restaurantRepository.findByIdForUpdate(id)
                .orElseThrow(() -> notFound(id));
        restaurant.setStrategyName(strategy);
        return toResponse(restaurant);
    }

    @Override
    public List<String> strategyNames() {
        return new ArrayList<>(registry.names());
    }

    private void saveDish(Restaurant restaurant, Map<String, Station> stationsByName,
                          CreateRestaurantRequest.DishRequest dishRequest) {
        Dish dish = new Dish(restaurant, dishRequest.getName().trim());
        for (CreateRestaurantRequest.StepRequest stepReq : dishRequest.getSteps()) {
            Station station = stationsByName.get(stepReq.getStation());
            if (station == null) {
                throw new InvalidRequestException("Dish '" + dishRequest.getName()
                        + "' uses unknown station '" + stepReq.getStation() + "'");
            }
            dish.addStep(station, stepReq.getDurationSeconds());
        }
        dishRepository.save(dish);
    }

    private void requireKnownStrategy(String strategy) {
        if (!registry.exists(strategy)) {
            throw new InvalidRequestException("Unknown strategy '" + strategy + "'. Available: " + registry.names());
        }
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        List<RestaurantResponse.StationView> stationViews = new ArrayList<>();
        for (Station station : stationRepository.findByRestaurantId(restaurant.getId())) {
            stationViews.add(new RestaurantResponse.StationView(
                    station.getId(), station.getName(), station.getCapacity()));
        }

        List<RestaurantResponse.DishView> dishViews = new ArrayList<>();
        for (Dish dish : dishRepository.findByRestaurantId(restaurant.getId())) {
            List<RestaurantResponse.StepView> stepViews = new ArrayList<>();
            for (DishStep step : dish.getSteps()) {
                stepViews.add(new RestaurantResponse.StepView(step.getStation().getName(), step.getDurationSec()));
            }
            dishViews.add(new RestaurantResponse.DishView(dish.getId(), dish.getName(), stepViews));
        }

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getStrategyName(),
                restaurant.getDefaultPrepSeconds(),
                stationViews,
                dishViews);
    }

    private static NotFoundException notFound(Long id) {
        return new NotFoundException("Restaurant " + id + " not found");
    }
}
