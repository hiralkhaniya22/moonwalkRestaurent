package com.moonwalk.kitchen.strategy;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Holds all available estimation strategies by name. */
@Component
public class StrategyRegistry {

    private final Map<String, EstimationStrategy> byName = new TreeMap<>();

    @Autowired
    public StrategyRegistry(List<EstimationStrategy> strategies) {
        for (EstimationStrategy strategy : strategies) {
            if (byName.put(strategy.name(), strategy) != null) {
                throw new IllegalStateException("Two strategies are named " + strategy.name());
            }
        }
    }

    public EstimationStrategy get(String name) {
        EstimationStrategy strategy = byName.get(name);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown strategy '" + name + "'. Available: " + byName.keySet());
        }
        return strategy;
    }

    public boolean exists(String name) {
        return byName.containsKey(name);
    }

    public Set<String> names() {
        return byName.keySet();
    }
}
