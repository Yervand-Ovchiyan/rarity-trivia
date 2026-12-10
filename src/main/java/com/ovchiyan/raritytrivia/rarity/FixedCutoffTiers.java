package com.ovchiyan.raritytrivia.rarity;

import java.util.List;

import org.springframework.stereotype.Component;

import com.ovchiyan.raritytrivia.game.Tier;

/**
 * Pattern: Strategy (concrete strategy).
 * The tier table from section 6: Common 15 or more, Uncommon 5 or more, Rare 1 or more, else Legendary.
 * Why: the cutoffs and base points live in this one table, so changing them touches nothing else.
 */
@Component
public class FixedCutoffTiers implements TierStrategy {

    private record Cutoff(double minPercent, Tier tier, int basePoints) {
    }

    /** Checked from the top. The first cutoff the percent reaches wins. */
    private static final List<Cutoff> CUTOFFS = List.of(
            new Cutoff(15, Tier.COMMON, 10),
            new Cutoff(5, Tier.UNCOMMON, 25),
            new Cutoff(1, Tier.RARE, 50),
            new Cutoff(0, Tier.LEGENDARY, 100));

    @Override
    public TierScore tierFor(double rarityPercent) {
        return CUTOFFS.stream()
                .filter(cutoff -> rarityPercent >= cutoff.minPercent())
                .findFirst()
                .map(cutoff -> new TierScore(cutoff.tier(), cutoff.basePoints()))
                .orElseThrow(() -> new IllegalArgumentException("Rarity percent cannot be negative: " + rarityPercent));
    }
}
