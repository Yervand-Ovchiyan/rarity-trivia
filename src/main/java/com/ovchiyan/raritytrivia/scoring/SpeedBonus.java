package com.ovchiyan.raritytrivia.scoring;

import java.time.Duration;

import com.ovchiyan.raritytrivia.game.Bonus;

/**
 * Pattern: Decorator (concrete decorator).
 * Adds 20 points when the answer arrives within 10 seconds of the server sending the question.
 * Why: the speed bonus is one class that wraps any other rule, so Speed and Combo modes share it.
 */
public class SpeedBonus extends ScoreDecorator {

    public static final String NAME = "SPEED";

    private static final Duration TIME_LIMIT = Duration.ofSeconds(10);
    private static final int POINTS = 20;

    public SpeedBonus(ScoreRule inner) {
        super(inner);
    }

    @Override
    protected Score addBonus(Score score, ScoreInput input) {
        if (input.elapsed().compareTo(TIME_LIMIT) > 0) {
            return score;
        }
        return score.withBonus(new Bonus(NAME, POINTS));
    }
}
