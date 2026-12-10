package com.ovchiyan.raritytrivia.game;

import java.util.List;

/**
 * The scored result of one answer. The game keeps one of these per answer.
 * For an invalid answer, matchedAnswer, rarityPercent, and tier are null.
 */
public record AnswerResult(
        String questionId,
        String questionText,
        String typed,
        boolean valid,
        String matchedAnswer,
        Double rarityPercent,
        Tier tier,
        int basePoints,
        List<Bonus> bonuses,
        int points,
        int totalScore) {
}
