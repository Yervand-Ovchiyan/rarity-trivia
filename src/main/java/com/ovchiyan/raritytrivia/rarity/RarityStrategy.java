package com.ovchiyan.raritytrivia.rarity;

/**
 * Pattern: Strategy (strategy interface).
 * Turns an answer's count and the question's total count into a rarity percent.
 * Why: the rarity math can change without touching the game flow in GameService.
 */
public interface RarityStrategy {

    /** The rarity percent, rounded to 1 decimal place, from the counts before this answer is added. */
    double percent(long answerCount, long totalCount);
}
