package com.ovchiyan.raritytrivia.matching;

import java.util.Optional;

import com.ovchiyan.raritytrivia.persistence.AnswerOption;

/**
 * Pattern: Chain of Responsibility (request).
 * What travels down the chain: the question, the text so far, and the match once one is found.
 * Why: each link reads and returns this one small object, and it tells the chain when to stop.
 */
public record AnswerCheck(String questionId, String text, AnswerOption match) {

    /** A typed answer to check against one question. */
    public static AnswerCheck forQuestion(String questionId, String typed) {
        return new AnswerCheck(questionId, typed, null);
    }

    /** Text to clean up only, with no question to match against. */
    public static AnswerCheck forText(String text) {
        return new AnswerCheck(null, text, null);
    }

    public AnswerCheck withText(String newText) {
        return new AnswerCheck(questionId, newText, match);
    }

    public AnswerCheck withMatch(AnswerOption newMatch) {
        return new AnswerCheck(questionId, text, newMatch);
    }

    public Optional<AnswerOption> matchFound() {
        return Optional.ofNullable(match);
    }

    /** True when a link found a match, or when nothing is left to clean or match. */
    public boolean isFinished() {
        return match != null || text.isEmpty();
    }
}
