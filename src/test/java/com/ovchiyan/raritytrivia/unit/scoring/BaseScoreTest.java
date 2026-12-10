package com.ovchiyan.raritytrivia.unit.scoring;

import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.FAST;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.answer;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.invalidAnswer;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.scoring.BaseScore;
import com.ovchiyan.raritytrivia.scoring.Score;

class BaseScoreTest {

    private final BaseScore base = new BaseScore();

    @Test
    void aValidAnswerScoresItsTierBasePoints() {
        Score score = base.score(answer(Tier.RARE, null, FAST));

        assertThat(score.basePoints()).isEqualTo(50);
        assertThat(score.points()).isEqualTo(50);
        assertThat(score.bonuses()).isEmpty();
    }

    @Test
    void anInvalidAnswerScoresZero() {
        Score score = base.score(invalidAnswer(Tier.LEGENDARY, FAST));

        assertThat(score.basePoints()).isZero();
        assertThat(score.points()).isZero();
    }

    @Test
    void addsNoBonusesEvenForAFastRareStreak() {
        assertThat(base.score(answer(Tier.LEGENDARY, Tier.RARE, FAST)).bonuses()).isEmpty();
    }
}
