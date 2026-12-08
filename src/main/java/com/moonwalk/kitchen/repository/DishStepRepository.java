package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.DishStep;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DishStepRepository extends JpaRepository<DishStep, Long> {

    /** All recipe steps of a restaurant in one query, already in execution order. */
    @Query("""
            select s.dish.id as dishId, s.station.id as stationId, s.durationSec as durationSec
            from DishStep s
            where s.dish.restaurant.id = :restaurantId
            order by s.dish.id, s.stepOrder
            """)
    List<DishStepRow> findRowsByRestaurant(@Param("restaurantId") Long restaurantId);
}
