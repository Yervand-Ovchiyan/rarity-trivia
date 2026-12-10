package com.ovchiyan.raritytrivia.web;

import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.persistence.Question;

/** A question as the page sees it, for example number 2 of 5. */
public record QuestionResponse(int number, int total, String questionId, String text) {

    /** The current question of the game, or null if the game is not in progress. */
    static QuestionResponse currentOf(GameSession session) {
        Question question = session.getCurrentQuestion();
        if (question == null) {
            return null;
        }
        return new QuestionResponse(session.getCurrentQuestionNumber(), session.getQuestionCount(),
                question.getId(), question.getText());
    }
}
