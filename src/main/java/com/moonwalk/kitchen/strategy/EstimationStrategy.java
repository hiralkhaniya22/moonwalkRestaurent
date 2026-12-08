package com.moonwalk.kitchen.strategy;

import java.time.Instant;

/**
 * An algorithm that predicts when an order will be ready.
 * To add a new algorithm: write a class that implements this interface and mark it @Component.
 * Spring finds it automatically and a restaurant can select it by name.
 * A strategy only reads the data it is given; it never talks to the database.
 */
public interface EstimationStrategy {

    /** Unique name, stored in the restaurant settings and in the estimation log. */
    String name();

    /**
     * @param snapshot the kitchen right now (the order being estimated is NOT in the backlog)
     * @param order    the new order
     * @return the time at which the order will be ready
     */
    Instant estimateReadyAt(KitchenSnapshot snapshot, OrderWork order);
}
