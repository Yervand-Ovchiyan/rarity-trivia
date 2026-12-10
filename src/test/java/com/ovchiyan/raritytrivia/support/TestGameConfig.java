package com.ovchiyan.raritytrivia.support;

import java.util.Random;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.persistence.QuestionRepository;
import com.ovchiyan.raritytrivia.persistence.SeedLoader;

/**
 * Test beans. @Primary makes the app use the test clock and the fixed random
 * source instead of the real ones from GameConfig.
 */
@TestConfiguration
public class TestGameConfig {

    public static final long RANDOM_SEED = 2026L;

    @Bean
    @Primary
    public MutableClock testClock() {
        return new MutableClock();
    }

    @Bean
    @Primary
    public Random testRandom() {
        return new Random(RANDOM_SEED);
    }

    @Bean
    public TestDataReset testDataReset(AliasRepository aliasRepository, AnswerOptionRepository answerOptionRepository,
            QuestionRepository questionRepository, SeedLoader seedLoader, MutableClock testClock, Random testRandom) {
        return new TestDataReset(aliasRepository, answerOptionRepository, questionRepository, seedLoader, testClock,
                testRandom);
    }
}
