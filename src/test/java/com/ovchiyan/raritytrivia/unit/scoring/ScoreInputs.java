package com.ovchiyan.raritytrivia.unit.scoring;

import java.time.Duration;

import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.rarity.TierScore;
import com.ovchiyan.raritytrivia.scoring.ScoreInput;

/** Short ways to build a ScoreInput in the scoring tests. Base points follow the section 6 table. */
final class ScoreInputs {

    static final Duration FAST = Duration.ofSeconds(3);
    static final Duration SLOW = Duration.ofSeconds(30);

    private ScoreInputs() {
    }

    static ScoreInput answer(Tier tier, Tier previousTier, Duration elapsed) {
        return new ScoreInput(new TierScore(tier, basePoints(tier)), previousTier, elapsed);
    }

    static ScoreInput invalidAnswer(Tier previousTier, Duration elapsed) {
        return new ScoreInput(null, previousTier, elapsed);
    }

    private static int basePoints(Tier tier) {
        return switch (tier) {
            case COMMON -> 10;
            case UNCOMMON -> 25;
            case RARE -> 50;
            case LEGENDARY -> 100;
        };
    }
}
