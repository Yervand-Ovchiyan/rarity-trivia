package com.ovchiyan.raritytrivia.unit.events;

import com.ovchiyan.raritytrivia.events.AnswerSubmittedEvent;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.Question;

/** Events for the listener tests, with an answer made in memory and never saved. */
final class EventSamples {

    private EventSamples() {
    }

    static AnswerOption mars() {
        return new Question("test-planet", "Test", "Name a planet.").addAnswer("Mars", "mars", 50);
    }

    static AnswerSubmittedEvent valid(GameSession session, AnswerOption match, Tier tier, int points) {
        return new AnswerSubmittedEvent(session, match, tier, points);
    }

    static AnswerSubmittedEvent invalid(GameSession session) {
        return new AnswerSubmittedEvent(session, null, null, 0);
    }
}
