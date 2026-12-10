package com.ovchiyan.raritytrivia.game;

/** Thrown when the game's current state does not allow an action. The web layer turns it into HTTP 409. */
public class GameStateException extends RuntimeException {

    public GameStateException(String message) {
        super(message);
    }
}
