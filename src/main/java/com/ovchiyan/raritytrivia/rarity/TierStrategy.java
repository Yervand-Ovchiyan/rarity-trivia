package com.ovchiyan.raritytrivia.rarity;

/**
 * Pattern: Strategy (strategy interface).
 * Maps a rarity percent to a tier and its base points.
 * Why: the tier cutoffs can change without touching the game flow in GameService.
 */
public interface TierStrategy {

    TierScore tierFor(double rarityPercent);
}
