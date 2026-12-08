package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.Restaurant;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    boolean existsByName(String name);

    /**
     * SELECT ... FOR UPDATE on the restaurant row. Every operation that changes a kitchen's queue
     * takes this lock first, so two concurrent orders can never compute their ETA from the same
     * stale backlog. Other restaurants are not affected (different rows).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Restaurant r where r.id = :id")
    Optional<Restaurant> findByIdForUpdate(@Param("id") Long id);
}
