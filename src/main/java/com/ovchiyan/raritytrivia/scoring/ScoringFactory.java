package com.ovchiyan.raritytrivia.scoring;

import org.springframework.stereotype.Component;

import com.ovchiyan.raritytrivia.game.GameMode;

/**
 * Pattern: Factory (simple factory).
 * Turns a game mode into its scoring stack: the base score with the mode's bonuses wrapped around it.
 * Why: the mode to bonus table lives in this one switch, so GameService never checks the mode.
 */
@Component
public class ScoringFactory {

    public ScoreRule forMode(GameMode mode) {
        return switch (mode) {
            case CLASSIC -> new BaseScore();
            case STREAK -> new StreakBonus(new BaseScore());
            case SPEED -> new SpeedBonus(new BaseScore());
            // Streak wraps the base first, so the speed bonus is added after the streak multiplies.
            case COMBO -> new SpeedBonus(new StreakBonus(new BaseScore()));
        };
    }
}
