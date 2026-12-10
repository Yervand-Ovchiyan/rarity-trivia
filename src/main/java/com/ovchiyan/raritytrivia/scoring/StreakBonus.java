package com.ovchiyan.raritytrivia.scoring;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.Tier;

/**
 * Pattern: Decorator (concrete decorator).
 * Multiplies the points by 1.5, rounded down, when this answer and the previous one are both Rare or Legendary.
 * Why: the streak bonus is one class that wraps any other rule, so Streak and Combo modes share it.
 */
public class StreakBonus extends ScoreDecorator {

    public static final String NAME = "STREAK";

    public StreakBonus(ScoreRule inner) {
        super(inner);
    }

    @Override
    protected Score addBonus(Score score, ScoreInput input) {
        if (!isRareOrLegendary(input.tier()) || !isRareOrLegendary(input.previousTier())) {
            return score;
        }
        // Integer math rounds down: 25 * 3 / 2 is 37, so 25 points become 37.
        int withStreak = score.points() * 3 / 2;
        return score.withBonus(new Bonus(NAME, withStreak - score.points()));
    }

    private static boolean isRareOrLegendary(Tier tier) {
        return tier != null && tier.isRareOrLegendary();
    }
}
