package com.moonwalk.kitchen.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A place in the kitchen (grill, fryer, oven ...).
 * {@code capacity} is how many dish steps it can handle at the same time.
 */
@Entity
@Table(name = "station", uniqueConstraints = @UniqueConstraint(name = "uk_station_restaurant_name", columnNames = {"restaurant_id", "name"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false)
    private int capacity;

    public Station(Restaurant restaurant, String name, int capacity) {
        this.restaurant = restaurant;
        this.name = name;
        this.capacity = capacity;
    }
}
