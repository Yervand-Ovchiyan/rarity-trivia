package com.ovchiyan.raritytrivia.game;

/** Thrown when a new game asks for a category that has no questions. The web layer turns it into HTTP 400. */
public class UnknownCategoryException extends RuntimeException {

    public UnknownCategoryException(String category) {
        super("Unknown category: " + category + ".");
    }
}
