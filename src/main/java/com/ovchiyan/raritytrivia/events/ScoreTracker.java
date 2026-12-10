package com.ovchiyan.raritytrivia.events;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Pattern: Observer (concrete observer).
 * Adds the answer's points to the game's total score.
 * Why: keeping the total is its own job, apart from working out the points.
 */
@Component
@Order(2)
public class ScoreTracker implements AnswerListener {

    @Override
    public void onAnswerSubmitted(AnswerSubmittedEvent event) {
        event.session().addPoints(event.points());
    }
}
