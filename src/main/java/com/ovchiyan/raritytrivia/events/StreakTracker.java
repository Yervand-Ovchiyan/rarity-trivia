package com.ovchiyan.raritytrivia.events;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Pattern: Observer (concrete observer).
 * A Rare or Legendary answer extends the game's streak. Any other answer resets it to 0.
 * Why: keeping the streak is its own job. The streak bonus reads the previous tier, not this counter.
 */
@Component
@Order(3)
public class StreakTracker implements AnswerListener {

    @Override
    public void onAnswerSubmitted(AnswerSubmittedEvent event) {
        if (event.tier() != null && event.tier().isRareOrLegendary()) {
            event.session().extendStreak();
        } else {
            event.session().resetStreak();
        }
    }
}
