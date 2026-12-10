package com.ovchiyan.raritytrivia.rarity;

import com.ovchiyan.raritytrivia.game.Tier;

/**
 * Pattern: Strategy (result).
 * What a TierStrategy returns: the tier and the base points that go with it.
 * Why: the tier and its points always come from the same cutoff, so they cannot disagree.
 */
public record TierScore(Tier tier, int basePoints) {
}
