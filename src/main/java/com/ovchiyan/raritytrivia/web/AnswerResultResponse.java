package com.ovchiyan.raritytrivia.web;

import java.util.List;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.Tier;

/** Body of POST /api/games/{gameId}/answers. The shape is in section 10 of the design decisions. */
public record AnswerResultResponse(
        String typed,
        boolean valid,
        String matchedAnswer,
        Double rarityPercent,
        Tier tier,
        int basePoints,
        List<Bonus> bonuses,
        int points,
        int totalScore,
        GameStatus state,
        QuestionResponse nextQuestion) {

    static AnswerResultResponse from(AnswerResult result, GameSession session) {
        return new AnswerResultResponse(result.typed(), result.valid(), result.matchedAnswer(),
                result.rarityPercent(), result.tier(), result.basePoints(), result.bonuses(), result.points(),
                result.totalScore(), session.getStatus(), QuestionResponse.currentOf(session));
    }
}
