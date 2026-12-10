package com.ovchiyan.raritytrivia.scoring;

/**
 * Pattern: Decorator (decorator).
 * Wraps another score rule, scores with it first, then may add one bonus on top.
 * Why: bonuses stack in any order without changing the base score code, and a 0 stays 0 here for all of them.
 */
public abstract class ScoreDecorator implements ScoreRule {

    private final ScoreRule inner;

    protected ScoreDecorator(ScoreRule inner) {
        this.inner = inner;
    }

    @Override
    public final Score score(ScoreInput input) {
        Score score = inner.score(input);
        if (score.points() == 0) {
            return score;
        }
        return addBonus(score, input);
    }

    /** Adds this decorator's bonus to a score above 0, or returns the score unchanged. */
    protected abstract Score addBonus(Score score, ScoreInput input);
}
