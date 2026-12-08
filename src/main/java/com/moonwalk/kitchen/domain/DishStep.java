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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One step of a recipe: use one slot of a station for {@code durationSec} seconds. */
@Entity
@Table(name = "dish_step")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DishStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_id")
    private Dish dish;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id")
    private Station station;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(name = "duration_sec", nullable = false)
    private int durationSec;

    DishStep(Dish dish, Station station, int stepOrder, int durationSec) {
        this.dish = dish;
        this.station = station;
        this.stepOrder = stepOrder;
        this.durationSec = durationSec;
    }
}
