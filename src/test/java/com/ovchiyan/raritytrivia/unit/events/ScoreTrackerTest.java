package com.ovchiyan.raritytrivia.unit.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.events.ScoreTracker;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class ScoreTrackerTest {

    private final ScoreTracker scoreTracker = new ScoreTracker();
    private final GameSession session = TestSessions.startedSession(new MutableClock());

    @Test
    void addsTheAnswersPointsToTheTotal() {
        scoreTracker.onAnswerSubmitted(EventSamples.valid(session, EventSamples.mars(), Tier.LEGENDARY, 170));

        assertThat(session.getTotalScore()).isEqualTo(170);
    }

    @Test
    void theTotalKeepsGrowingWithEachAnswer() {
        scoreTracker.onAnswerSubmitted(EventSamples.valid(session, EventSamples.mars(), Tier.RARE, 70));
        scoreTracker.onAnswerSubmitted(EventSamples.valid(session, EventSamples.mars(), Tier.LEGENDARY, 170));

        assertThat(session.getTotalScore()).isEqualTo(240);
    }

    @Test
    void anInvalidAnswerAddsNothing() {
        scoreTracker.onAnswerSubmitted(EventSamples.invalid(session));

        assertThat(session.getTotalScore()).isZero();
    }

    @Test
    void itLeavesTheCountAlone() {
        AnswerOption mars = EventSamples.mars();

        scoreTracker.onAnswerSubmitted(EventSamples.valid(session, mars, Tier.COMMON, 10));

        assertThat(mars.getAnswerCount()).isEqualTo(50);
    }
}
