package com.ovchiyan.raritytrivia.scoring;

import java.time.Duration;

import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.rarity.TierScore;

/**
 * Pattern: Decorator (input).
 * What each score rule reads: the tier and base points (null if invalid), the previous tier, and the time taken.
 * Why: every rule in the stack gets the same facts, so no rule has to ask GameService for more.
 */
public record ScoreInput(TierScore tierScore, Tier previousTier, Duration elapsed) {

    public boolean isValid() {
        return tierScore != null;
    }

    /** This answer's tier, or null for an invalid answer. */
    public Tier tier() {
        return isValid() ? tierScore.tier() : null;
    }
}
