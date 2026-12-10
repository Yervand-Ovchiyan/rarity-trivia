package com.ovchiyan.raritytrivia.game.state;

import java.util.function.Supplier;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;

/**
 * Pattern: State (concrete state).
 * A game after its last answer. Only the summary can be read. It cannot start again or take answers.
 * Why: the rules for a finished game live in this one class.
 */
public class FinishedState implements GameState {

    @Override
    public GameStatus status() {
        return GameStatus.FINISHED;
    }

    @Override
    public boolean hasCurrentQuestion() {
        return false;
    }

    @Override
    public void start(GameSession session) {
        throw new GameStateException("This game is finished. Create a new game to play again.");
    }

    @Override
    public AnswerResult answer(GameSession session, Supplier<AnswerResult> scoring) {
        throw new GameStateException("This game is finished. It does not take more answers.");
    }
}
