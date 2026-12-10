package com.ovchiyan.raritytrivia.game;

/** One bonus added to an answer's points, for example STREAK with 25 points. */
public record Bonus(String name, int points) {
}
