package com.moonwalk.kitchen.config;

import com.moonwalk.kitchen.dto.CreateRestaurantRequest;
import com.moonwalk.kitchen.dto.CreateRestaurantRequest.DishRequest;
import com.moonwalk.kitchen.dto.CreateRestaurantRequest.StationRequest;
import com.moonwalk.kitchen.dto.CreateRestaurantRequest.StepRequest;
import com.moonwalk.kitchen.dto.RestaurantResponse;
import com.moonwalk.kitchen.repository.RestaurantRepository;
import com.moonwalk.kitchen.service.RestaurantService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Runs once on startup to seed the demo "MoonWalk" restaurant if it does not exist yet. */
@Component
@ConditionalOnProperty(name = "moonwalk.seed-demo", havingValue = "true")
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    private static final String NAME = "MoonWalk";

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantService restaurantService;

    @Override
    public void run(ApplicationArguments args) {
        if (restaurantRepository.existsByName(NAME)) {
            return;
        }

        List<StationRequest> stations = List.of(
                new StationRequest("grill", 2),
                new StationRequest("fryer", 1),
                new StationRequest("assembly", 2),
                new StationRequest("oven", 1));

        List<DishRequest> dishes = List.of(
                new DishRequest("Comet Burger", List.of(new StepRequest("grill", 360), new StepRequest("assembly", 120))),
                new DishRequest("Galaxy Fries", List.of(new StepRequest("fryer", 240))),
                new DishRequest("Asteroid Pizza", List.of(new StepRequest("assembly", 120), new StepRequest("oven", 420))),
                new DishRequest("Nebula Shake", List.of(new StepRequest("assembly", 90))));

        CreateRestaurantRequest request = new CreateRestaurantRequest(NAME, "STATION_AWARE", 600, stations, dishes);
        RestaurantResponse created = restaurantService.create(request);
        log.info("Created demo restaurant '{}' with id {}", NAME, created.getId());
    }
}
