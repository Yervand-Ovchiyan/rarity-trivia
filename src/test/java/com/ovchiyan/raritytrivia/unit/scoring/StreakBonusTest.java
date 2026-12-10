package com.ovchiyan.raritytrivia.unit.scoring;

import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.SLOW;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.answer;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.invalidAnswer;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.scoring.BaseScore;
import com.ovchiyan.raritytrivia.scoring.Score;
import com.ovchiyan.raritytrivia.scoring.StreakBonus;

class StreakBonusTest {

    private final StreakBonus streak = new StreakBonus(new BaseScore());

    @Test
    void aRareAfterARareGetsHalfItsPointsAgain() {
        Score score = streak.score(answer(Tier.RARE, Tier.RARE, SLOW));

        assertThat(score.bonuses()).containsExactly(new Bonus("STREAK", 25));
        assertThat(score.points()).isEqualTo(75);
    }

    @Test
    void aLegendaryAfterARareScores150() {
        assertThat(streak.score(answer(Tier.LEGENDARY, Tier.RARE, SLOW)).points()).isEqualTo(150);
    }

    @Test
    void theMultiplierRoundsDown() {
        // A base of 25 is not Rare, so this wraps a rule that always gives 25 points to check the math alone.
        StreakBonus onOddPoints = new StreakBonus(input -> Score.base(25));

        Score score = onOddPoints.score(answer(Tier.RARE, Tier.LEGENDARY, SLOW));

        assertThat(score.points()).isEqualTo(37);
        assertThat(score.bonuses()).containsExactly(new Bonus("STREAK", 12));
    }

    @Test
    void theFirstAnswerOfAGameNeverGetsTheBonus() {
        assertThat(streak.score(answer(Tier.LEGENDARY, null, SLOW)).bonuses()).isEmpty();
    }

    @Test
    void aRareAfterAnUncommonGetsNoBonus() {
        assertThat(streak.score(answer(Tier.RARE, Tier.UNCOMMON, SLOW)).bonuses()).isEmpty();
    }

    @Test
    void aCommonAfterALegendaryGetsNoBonus() {
        assertThat(streak.score(answer(Tier.COMMON, Tier.LEGENDARY, SLOW)).points()).isEqualTo(10);
    }

    @Test
    void anInvalidAnswerAfterARareStaysZero() {
        Score score = streak.score(invalidAnswer(Tier.RARE, SLOW));

        assertThat(score.points()).isZero();
        assertThat(score.bonuses()).isEmpty();
    }
}
