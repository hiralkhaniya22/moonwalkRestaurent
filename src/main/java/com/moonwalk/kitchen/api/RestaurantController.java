package com.moonwalk.kitchen.api;

import com.moonwalk.kitchen.dto.CreateRestaurantRequest;
import com.moonwalk.kitchen.dto.RestaurantResponse;
import com.moonwalk.kitchen.dto.UpdateStrategyRequest;
import com.moonwalk.kitchen.service.RestaurantService;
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
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    /** Onboards a new restaurant along with its stations and menu dishes. */
    @PostMapping("/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse create(@Valid @RequestBody CreateRestaurantRequest request) {
        return restaurantService.create(request);
    }

    /** Lists all onboarded restaurants. */
    @GetMapping("/restaurants")
    public List<RestaurantResponse> list() {
        return restaurantService.list();
    }

    /** Returns details, stations, and menu of a single restaurant. */
    @GetMapping("/restaurants/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        return restaurantService.get(id);
    }

    /** Adds a new dish to an existing restaurant's menu. */
    @PostMapping("/restaurants/{id}/dishes")
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse addDish(@PathVariable Long id,
                                      @Valid @RequestBody CreateRestaurantRequest.DishRequest request) {
        return restaurantService.addDish(id, request);
    }

    /** Changes the estimation algorithm used by a restaurant. */
    @PatchMapping("/restaurants/{id}/strategy")
    public RestaurantResponse changeStrategy(@PathVariable Long id, @Valid @RequestBody UpdateStrategyRequest request) {
        return restaurantService.changeStrategy(id, request.getStrategy());
    }

    /** Lists all available estimation algorithm names. */
    @GetMapping("/strategies")
    public List<String> strategies() {
        return restaurantService.strategyNames();
    }
}
