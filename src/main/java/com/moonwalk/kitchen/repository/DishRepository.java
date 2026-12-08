package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.Dish;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DishRepository extends JpaRepository<Dish, Long> {

    List<Dish> findByRestaurantId(Long restaurantId);

    /** Used to verify that every ordered dish really belongs to the restaurant. */
    List<Dish> findByIdInAndRestaurantId(Collection<Long> ids, Long restaurantId);
}
