package com.ovchiyan.raritytrivia.scoring;

/**
 * Pattern: Decorator (concrete component).
 * The tier's base points for a valid answer, and 0 for an invalid one.
 * Why: it is the core every mode starts from. Bonuses wrap it and never change this code.
 */
public class BaseScore implements ScoreRule {

    @Override
    public Score score(ScoreInput input) {
        return Score.base(input.isValid() ? input.tierScore().basePoints() : 0);
    }
}
