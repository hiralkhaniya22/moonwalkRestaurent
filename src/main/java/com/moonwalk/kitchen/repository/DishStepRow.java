package com.moonwalk.kitchen.repository;

/**
 * One recipe step as a flat row. The names must match the aliases in the query of
 * DishStepRepository (select ... as dishId). Spring Data fills it, no class or constructor needed.
 */
public interface DishStepRow {

    Long getDishId();

    Long getStationId();

    Integer getDurationSec();
}
