package com.ovchiyan.raritytrivia.unit.scoring;

import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.FAST;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.answer;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.scoring.BaseScore;
import com.ovchiyan.raritytrivia.scoring.Score;
import com.ovchiyan.raritytrivia.scoring.ScoringFactory;
import com.ovchiyan.raritytrivia.scoring.SpeedBonus;
import com.ovchiyan.raritytrivia.scoring.StreakBonus;

/**
 * Each mode's stack, checked by what it scores for a fast Legendary after a Rare.
 * That answer earns both bonuses when a mode allows them.
 */
class ScoringFactoryTest {

    private final ScoringFactory factory = new ScoringFactory();

    private Score fastLegendaryOnAStreak(GameMode mode) {
        return factory.forMode(mode).score(answer(Tier.LEGENDARY, Tier.RARE, FAST));
    }

    @Test
    void classicIsTheBaseScoreOnly() {
        assertThat(factory.forMode(GameMode.CLASSIC)).isInstanceOf(BaseScore.class);
        assertThat(fastLegendaryOnAStreak(GameMode.CLASSIC).points()).isEqualTo(100);
    }

    @Test
    void streakWrapsTheBaseInTheStreakBonus() {
        assertThat(factory.forMode(GameMode.STREAK)).isInstanceOf(StreakBonus.class);
        assertThat(fastLegendaryOnAStreak(GameMode.STREAK).bonuses()).containsExactly(new Bonus("STREAK", 50));
    }

    @Test
    void speedWrapsTheBaseInTheSpeedBonus() {
        assertThat(factory.forMode(GameMode.SPEED)).isInstanceOf(SpeedBonus.class);
        assertThat(fastLegendaryOnAStreak(GameMode.SPEED).bonuses()).containsExactly(new Bonus("SPEED", 20));
    }

    @Test
    void comboAddsTheStreakBonusThenTheSpeedBonus() {
        Score score = fastLegendaryOnAStreak(GameMode.COMBO);

        assertThat(factory.forMode(GameMode.COMBO)).isInstanceOf(SpeedBonus.class);
        assertThat(score.bonuses()).containsExactly(new Bonus("STREAK", 50), new Bonus("SPEED", 20));
        assertThat(score.points()).isEqualTo(170);
    }

    @Test
    void everyModeHasAStack() {
        for (GameMode mode : GameMode.values()) {
            assertThat(factory.forMode(mode)).as(mode.name()).isNotNull();
        }
    }
}
