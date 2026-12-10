package com.ovchiyan.raritytrivia.support;

import java.util.Random;

import org.springframework.boot.DefaultApplicationArguments;

import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.persistence.QuestionRepository;
import com.ovchiyan.raritytrivia.persistence.SeedLoader;

/**
 * Puts the test world back to a known start before each test: the database
 * holds the test seed again, the clock is back at its start time, and the
 * random source starts over from its seed.
 *
 * Valid answers raise counts, and the in memory database lives for the whole
 * test run, so without this one test could change the tiers another test sees.
 * The class name and reset() stay the same in version 2, because the frozen
 * acceptance tests call them.
 */
public class TestDataReset {

    private final AliasRepository aliasRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;
    private final SeedLoader seedLoader;
    private final MutableClock clock;
    private final Random random;

    public TestDataReset(AliasRepository aliasRepository, AnswerOptionRepository answerOptionRepository,
            QuestionRepository questionRepository, SeedLoader seedLoader, MutableClock clock, Random random) {
        this.aliasRepository = aliasRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.questionRepository = questionRepository;
        this.seedLoader = seedLoader;
        this.clock = clock;
        this.random = random;
    }

    public void reset() {
        // Delete children before parents, then let the seed loader fill the empty tables again.
        aliasRepository.deleteAllInBatch();
        answerOptionRepository.deleteAllInBatch();
        questionRepository.deleteAllInBatch();
        seedLoader.run(new DefaultApplicationArguments());

        clock.reset();
        random.setSeed(TestGameConfig.RANDOM_SEED);
    }
}
