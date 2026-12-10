package com.ovchiyan.raritytrivia.game.state;

import java.util.function.Supplier;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;

/**
 * Pattern: State (concrete state).
 * A new game. It can start, which sends question 1. It cannot take answers yet.
 * Why: the rules for a game that has not started live in this one class.
 */
public class NotStartedState implements GameState {

    @Override
    public GameStatus status() {
        return GameStatus.NOT_STARTED;
    }

    @Override
    public boolean hasCurrentQuestion() {
        return false;
    }

    @Override
    public void start(GameSession session) {
        session.changeState(new InProgressState());
        session.sendCurrentQuestion();
    }

    @Override
    public AnswerResult answer(GameSession session, Supplier<AnswerResult> scoring) {
        throw new GameStateException("This game has not started yet. Start it before you answer.");
    }
}
