package com.ovchiyan.raritytrivia.scoring;

import java.util.ArrayList;
import java.util.List;

import com.ovchiyan.raritytrivia.game.Bonus;

/**
 * Pattern: Decorator (result).
 * An answer's base points, each bonus by name, and the points with every bonus added.
 * Why: each decorator adds its bonus here by name, so the API can still list every bonus.
 */
public record Score(int basePoints, List<Bonus> bonuses, int points) {

    public Score {
        bonuses = List.copyOf(bonuses);
    }

    /** A score with base points only and no bonuses yet. */
    public static Score base(int basePoints) {
        return new Score(basePoints, List.of(), basePoints);
    }

    /** A new score with the bonus listed and its points added. */
    public Score withBonus(Bonus bonus) {
        List<Bonus> allBonuses = new ArrayList<>(bonuses);
        allBonuses.add(bonus);
        return new Score(basePoints, allBonuses, points + bonus.points());
    }
}
