package com.ovchiyan.raritytrivia.unit.events;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ovchiyan.raritytrivia.events.AnswerListener;
import com.ovchiyan.raritytrivia.events.AnswerPublisher;
import com.ovchiyan.raritytrivia.events.AnswerSubmittedEvent;
import com.ovchiyan.raritytrivia.events.CountUpdater;
import com.ovchiyan.raritytrivia.events.ScoreTracker;
import com.ovchiyan.raritytrivia.events.StreakTracker;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.ServiceTest;
import com.ovchiyan.raritytrivia.support.TestSessions;

/**
 * The publisher sends each event to every listener in order. The first test checks the
 * order Spring gives the real listeners. The others use a publisher made by hand.
 */
@ServiceTest
class AnswerPublisherTest {

    @Autowired
    private AnswerPublisher springPublisher;

    private final GameSession session = TestSessions.startedSession(new MutableClock());

    @Test
    void springInjectsTheThreeListenersInTheirOrder() {
        assertThat(springPublisher.getListeners())
                .extracting(listener -> listener.getClass().getSimpleName())
                .containsExactly(CountUpdater.class.getSimpleName(), ScoreTracker.class.getSimpleName(),
                        StreakTracker.class.getSimpleName());
    }

    @Test
    void oneEventReachesEveryListenerInTheListOrder() {
        List<String> calls = new ArrayList<>();
        AnswerPublisher publisher = new AnswerPublisher(List.of(
                event -> calls.add("first"),
                event -> calls.add("second"),
                event -> calls.add("third")));

        publisher.publish(EventSamples.invalid(session));

        assertThat(calls).containsExactly("first", "second", "third");
    }

    @Test
    void everyListenerGetsTheSameEvent() {
        List<AnswerSubmittedEvent> received = new ArrayList<>();
        AnswerListener recorder = received::add;
        AnswerPublisher publisher = new AnswerPublisher(List.of(recorder, recorder));
        AnswerSubmittedEvent event = EventSamples.valid(session, EventSamples.mars(), Tier.RARE, 50);

        publisher.publish(event);

        assertThat(received).containsExactly(event, event);
    }

    @Test
    void theRealListenersUpdateTheCountTheTotalAndTheStreak() {
        AnswerOption mars = EventSamples.mars();

        springPublisher.publish(EventSamples.valid(session, mars, Tier.LEGENDARY, 100));

        assertThat(mars.getAnswerCount()).isEqualTo(51);
        assertThat(session.getTotalScore()).isEqualTo(100);
        assertThat(session.getStreak()).isEqualTo(1);
    }
}
