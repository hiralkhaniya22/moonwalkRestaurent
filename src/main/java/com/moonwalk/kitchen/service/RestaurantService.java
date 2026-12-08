package com.moonwalk.kitchen.service;

import com.moonwalk.kitchen.dto.CreateRestaurantRequest;
import com.moonwalk.kitchen.dto.RestaurantResponse;
import java.util.List;

/** Handles onboarding restaurants, adding dishes, and switching estimation strategies. */
public interface RestaurantService {

    /** Creates a restaurant with its stations and menu in one transaction. */
    RestaurantResponse create(CreateRestaurantRequest request);

    List<RestaurantResponse> list();

    RestaurantResponse get(Long id);

    RestaurantResponse addDish(Long restaurantId, CreateRestaurantRequest.DishRequest dishRequest);

    RestaurantResponse changeStrategy(Long id, String strategy);

    List<String> strategyNames();
}
