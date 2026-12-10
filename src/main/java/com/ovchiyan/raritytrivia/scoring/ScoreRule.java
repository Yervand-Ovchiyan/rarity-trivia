package com.ovchiyan.raritytrivia.scoring;

/**
 * Pattern: Decorator (component).
 * Anything that can score an answer: the base score, or a bonus wrapped around another rule.
 * Why: GameService calls score() the same way, whatever bonuses the mode stacks on top.
 */
public interface ScoreRule {

    Score score(ScoreInput input);
}
