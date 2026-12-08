package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.Station;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, Long> {

    List<Station> findByRestaurantId(Long restaurantId);
}
