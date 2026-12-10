package com.ovchiyan.raritytrivia.web;

import java.util.ArrayList;
import java.util.List;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.Tier;

/** Body of GET /api/games/{gameId}: the state of the game and every answer so far. */
public record GameSummaryResponse(
        String gameId,
        String category,
        GameMode mode,
        GameStatus state,
        int totalScore,
        int streak,
        QuestionResponse currentQuestion,
        List<AnswerRow> answers) {

    /** One row of the end screen table. */
    public record AnswerRow(int number, String questionText, String typed, boolean valid, String matchedAnswer,
            Tier tier, int points) {
    }

    static GameSummaryResponse from(GameSession session) {
        List<AnswerRow> rows = new ArrayList<>();
        List<AnswerResult> answers = session.getAnswers();
        for (int i = 0; i < answers.size(); i++) {
            AnswerResult answer = answers.get(i);
            rows.add(new AnswerRow(i + 1, answer.questionText(), answer.typed(), answer.valid(),
                    answer.matchedAnswer(), answer.tier(), answer.points()));
        }
        return new GameSummaryResponse(session.getId(), session.getCategory(), session.getMode(),
                session.getStatus(), session.getTotalScore(), session.getStreak(),
                QuestionResponse.currentOf(session), rows);
    }
}
