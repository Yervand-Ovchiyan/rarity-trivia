package com.ovchiyan.raritytrivia.game.state;

import java.util.function.Supplier;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStatus;

/**
 * Pattern: State (state interface).
 * One stage of a game's life. Each stage decides whether start and answer are allowed, and what they do.
 * Why: each state class answers for itself, so there are no if statements on a status field.
 */
public interface GameState {

    /** The name of this state, as the API shows it. */
    GameStatus status();

    /** Whether the player has a question to answer right now. */
    boolean hasCurrentQuestion();

    /** Starts the game, or throws GameStateException if this state does not allow it. */
    void start(GameSession session);

    /**
     * Runs the scoring for one answer and moves the game on, or throws GameStateException
     * before any scoring runs if this state does not allow answers.
     */
    AnswerResult answer(GameSession session, Supplier<AnswerResult> scoring);
}
