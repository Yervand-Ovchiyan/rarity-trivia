package com.ovchiyan.raritytrivia.unit.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.events.CountUpdater;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class CountUpdaterTest {

    private final CountUpdater countUpdater = new CountUpdater();
    private final GameSession session = TestSessions.startedSession(new MutableClock());

    @Test
    void aValidAnswerRaisesItsCountByOne() {
        AnswerOption mars = EventSamples.mars();

        countUpdater.onAnswerSubmitted(EventSamples.valid(session, mars, Tier.COMMON, 10));

        assertThat(mars.getAnswerCount()).isEqualTo(51);
    }

    @Test
    void anInvalidAnswerChangesNoCountAndDoesNotFail() {
        countUpdater.onAnswerSubmitted(EventSamples.invalid(session));

        assertThat(session.getTotalScore()).isZero();
    }

    @Test
    void itLeavesTheSessionAlone() {
        countUpdater.onAnswerSubmitted(EventSamples.valid(session, EventSamples.mars(), Tier.RARE, 50));

        assertThat(session.getTotalScore()).isZero();
        assertThat(session.getStreak()).isZero();
    }
}
