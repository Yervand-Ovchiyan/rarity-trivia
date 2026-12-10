package com.ovchiyan.raritytrivia.events;

/**
 * Pattern: Observer (observer interface).
 * Something that reacts after an answer is scored.
 * Why: a new reaction is one new class that implements this, and the game code does not change.
 */
public interface AnswerListener {

    void onAnswerSubmitted(AnswerSubmittedEvent event);
}
