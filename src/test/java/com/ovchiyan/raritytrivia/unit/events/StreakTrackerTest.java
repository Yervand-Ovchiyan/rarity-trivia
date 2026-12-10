package com.ovchiyan.raritytrivia.unit.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.events.StreakTracker;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class StreakTrackerTest {

    private final StreakTracker streakTracker = new StreakTracker();
    private final GameSession session = TestSessions.startedSession(new MutableClock());

    private void answerWith(Tier tier) {
        streakTracker.onAnswerSubmitted(EventSamples.valid(session, EventSamples.mars(), tier, 10));
    }

    @Test
    void rareAndLegendaryAnswersExtendTheStreak() {
        answerWith(Tier.RARE);
        answerWith(Tier.LEGENDARY);

        assertThat(session.getStreak()).isEqualTo(2);
    }

    @Test
    void aCommonAnswerResetsTheStreak() {
        answerWith(Tier.RARE);
        answerWith(Tier.COMMON);

        assertThat(session.getStreak()).isZero();
    }

    @Test
    void anUncommonAnswerResetsTheStreak() {
        answerWith(Tier.LEGENDARY);
        answerWith(Tier.UNCOMMON);

        assertThat(session.getStreak()).isZero();
    }

    @Test
    void anInvalidAnswerResetsTheStreak() {
        answerWith(Tier.LEGENDARY);
        streakTracker.onAnswerSubmitted(EventSamples.invalid(session));

        assertThat(session.getStreak()).isZero();
    }

    @Test
    void aRareAnswerAfterAResetStartsAgainAtOne() {
        answerWith(Tier.RARE);
        answerWith(Tier.COMMON);
        answerWith(Tier.RARE);

        assertThat(session.getStreak()).isEqualTo(1);
    }
}
