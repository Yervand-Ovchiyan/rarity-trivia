package com.ovchiyan.raritytrivia.game;

/** Thrown when no game has the given id. The web layer turns it into HTTP 404. */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String gameId) {
        super("No game found with id " + gameId + ".");
    }
}
