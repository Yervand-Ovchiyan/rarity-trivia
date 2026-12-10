package com.ovchiyan.raritytrivia.game.state;

import java.util.function.Supplier;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;

/**
 * Pattern: State (concrete state).
 * A game being played. It takes answers, sends the next question, and finishes after the last one.
 * Why: the rules for a game in progress live in this one class.
 */
public class InProgressState implements GameState {

    @Override
    public GameStatus status() {
        return GameStatus.IN_PROGRESS;
    }

    @Override
    public boolean hasCurrentQuestion() {
        return true;
    }

    @Override
    public void start(GameSession session) {
        throw new GameStateException("This game has already started.");
    }

    @Override
    public AnswerResult answer(GameSession session, Supplier<AnswerResult> scoring) {
        AnswerResult result = scoring.get();
        session.addAnswer(result);
        session.moveToNextQuestion();
        if (session.hasMoreQuestions()) {
            session.sendCurrentQuestion();
        } else {
            session.changeState(new FinishedState());
        }
        return result;
    }
}
