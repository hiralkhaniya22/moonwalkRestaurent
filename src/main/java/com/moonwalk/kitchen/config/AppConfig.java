package com.moonwalk.kitchen.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /**
     * All "what time is it" logic goes through this Clock instead of Instant.now().
     * Tests replace it with a controllable clock, so time-based behaviour is deterministic.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
