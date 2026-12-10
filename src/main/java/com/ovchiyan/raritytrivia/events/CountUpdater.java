package com.ovchiyan.raritytrivia.events;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Pattern: Observer (concrete observer).
 * Adds 1 to the matched answer's count. Invalid answers change no count.
 * Why: saving counts is its own job, apart from scoring and the session.
 */
@Component
@Order(1)
public class CountUpdater implements AnswerListener {

    @Override
    public void onAnswerSubmitted(AnswerSubmittedEvent event) {
        if (event.isValid()) {
            // The answer is loaded inside submitAnswer's transaction, so the new count is saved when it ends.
            event.match().incrementCount();
        }
    }
}
