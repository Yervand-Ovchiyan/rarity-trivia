package com.ovchiyan.raritytrivia.game;

import java.time.Clock;
import java.util.Random;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The clock and the random source are beans, so tests can swap them for a
 * clock they move by hand and a random source with a fixed seed.
 */
@Configuration
public class GameConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public Random random() {
        return new Random();
    }
}
