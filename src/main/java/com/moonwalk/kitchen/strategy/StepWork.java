package com.moonwalk.kitchen.strategy;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** One step of a dish: use one slot of a station for some seconds. */
@Getter
@AllArgsConstructor
public class StepWork {

    private final long stationId;
    private final int durationSec;
}
