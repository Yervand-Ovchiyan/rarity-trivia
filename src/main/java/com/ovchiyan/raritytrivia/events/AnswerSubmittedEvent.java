package com.ovchiyan.raritytrivia.events;

import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;

/**
 * Pattern: Observer (event).
 * One scored answer: the game, the matched answer and tier (both null if invalid), and the points.
 * Why: every listener reads what it needs from this one record, so the game does not care who reacts.
 */
public record AnswerSubmittedEvent(GameSession session, AnswerOption match, Tier tier, int points) {

    public boolean isValid() {
        return match != null;
    }
}
