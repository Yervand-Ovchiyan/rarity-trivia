package com.ovchiyan.raritytrivia.unit.scoring;

import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.FAST;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.answer;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.invalidAnswer;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.scoring.BaseScore;
import com.ovchiyan.raritytrivia.scoring.Score;
import com.ovchiyan.raritytrivia.scoring.ScoreDecorator;
import com.ovchiyan.raritytrivia.scoring.ScoreInput;
import com.ovchiyan.raritytrivia.scoring.ScoreRule;
import com.ovchiyan.raritytrivia.scoring.SpeedBonus;
import com.ovchiyan.raritytrivia.scoring.StreakBonus;

/** How decorators stack, and the rule every decorator shares: a score of 0 stays 0. */
class ScoreDecoratorTest {

    @Test
    void streakThenSpeedScores170ForAFastLegendaryOnAStreak() {
        ScoreRule combo = new SpeedBonus(new StreakBonus(new BaseScore()));

        Score score = combo.score(answer(Tier.LEGENDARY, Tier.RARE, FAST));

        // 100 * 1.5 + 20
        assertThat(score.points()).isEqualTo(170);
        assertThat(score.basePoints()).isEqualTo(100);
        assertThat(score.bonuses()).containsExactly(new Bonus("STREAK", 50), new Bonus("SPEED", 20));
    }

    @Test
    void theOrderOfTheDecoratorsChangesTheScore() {
        ScoreRule speedFirst = new StreakBonus(new SpeedBonus(new BaseScore()));

        // (100 + 20) * 1.5, which is why the factory wraps streak first.
        assertThat(speedFirst.score(answer(Tier.LEGENDARY, Tier.RARE, FAST)).points()).isEqualTo(180);
    }

    @Test
    void zeroStaysZeroThroughEveryDecorator() {
        ScoreRule combo = new SpeedBonus(new StreakBonus(new BaseScore()));

        Score score = combo.score(invalidAnswer(Tier.LEGENDARY, FAST));

        assertThat(score.points()).isZero();
        assertThat(score.bonuses()).isEmpty();
    }

    @Test
    void aDecoratorDoesNotRunItsBonusOnAZeroScore() {
        CountingDecorator counting = new CountingDecorator(new BaseScore());

        counting.score(invalidAnswer(null, FAST));

        assertThat(counting.calls).isZero();
    }

    @Test
    void aDecoratorRunsItsBonusOnAScoreAboveZero() {
        CountingDecorator counting = new CountingDecorator(new BaseScore());

        counting.score(answer(Tier.COMMON, null, FAST));

        assertThat(counting.calls).isEqualTo(1);
    }

    /** A decorator that adds nothing and counts how often it is asked for a bonus. */
    private static class CountingDecorator extends ScoreDecorator {

        private int calls;

        CountingDecorator(ScoreRule inner) {
            super(inner);
        }

        @Override
        protected Score addBonus(Score score, ScoreInput input) {
            calls++;
            return score;
        }
    }
}
