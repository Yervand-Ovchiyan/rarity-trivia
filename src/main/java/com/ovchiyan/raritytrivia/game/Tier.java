package com.ovchiyan.raritytrivia.game;

/** How rare a valid answer is. Invalid answers have no tier. */
public enum Tier {
    COMMON,
    UNCOMMON,
    RARE,
    LEGENDARY;

    /** Rare and Legendary answers build a streak. Common and Uncommon answers break it. */
    public boolean isRareOrLegendary() {
        return this == RARE || this == LEGENDARY;
    }
}
