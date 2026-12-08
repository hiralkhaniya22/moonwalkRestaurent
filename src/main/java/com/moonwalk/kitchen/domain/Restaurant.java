package com.moonwalk.kitchen.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One restaurant. Every other table points to a restaurant, so one server can serve many restaurants.
 * The restaurant row is also the lock we take when an order is placed (see OrderService).
 */
@Entity
@Table(name = "restaurant", uniqueConstraints = @UniqueConstraint(name = "uk_restaurant_name", columnNames = "name"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA needs an empty constructor
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    /** Name of the algorithm used for this restaurant (FIFO, STATION_AWARE ...). */
    @Setter
    @Column(name = "strategy_name", nullable = false, length = 60)
    private String strategyName;

    /** Time shown to the customer when the algorithm fails. */
    @Column(name = "default_prep_seconds", nullable = false)
    private int defaultPrepSeconds;

    // The id is created by the database, so Lombok's all-args constructor (which includes the id) cannot be used here.
    public Restaurant(String name, String strategyName, int defaultPrepSeconds) {
        this.name = name;
        this.strategyName = strategyName;
        this.defaultPrepSeconds = defaultPrepSeconds;
    }
}
