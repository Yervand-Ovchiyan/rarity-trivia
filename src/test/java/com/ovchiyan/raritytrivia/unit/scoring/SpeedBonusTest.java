package com.ovchiyan.raritytrivia.unit.scoring;

import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.FAST;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.answer;
import static com.ovchiyan.raritytrivia.unit.scoring.ScoreInputs.invalidAnswer;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.scoring.BaseScore;
import com.ovchiyan.raritytrivia.scoring.Score;
import com.ovchiyan.raritytrivia.scoring.SpeedBonus;

class SpeedBonusTest {

    private final SpeedBonus speed = new SpeedBonus(new BaseScore());

    private Score commonAnswerAfter(Duration elapsed) {
        return speed.score(answer(Tier.COMMON, null, elapsed));
    }

    @Test
    void anAnswerAtNineSecondsGetsTwentyPoints() {
        Score score = commonAnswerAfter(Duration.ofSeconds(9));

        assertThat(score.bonuses()).containsExactly(new Bonus("SPEED", 20));
        assertThat(score.points()).isEqualTo(30);
    }

    @Test
    void anAnswerAtExactlyTenSecondsStillGetsTheBonus() {
        assertThat(commonAnswerAfter(Duration.ofSeconds(10)).points()).isEqualTo(30);
    }

    @Test
    void anAnswerJustOverTenSecondsGetsNoBonus() {
        assertThat(commonAnswerAfter(Duration.ofMillis(10_001)).bonuses()).isEmpty();
    }

    @Test
    void anAnswerAtElevenSecondsGetsNoBonus() {
        assertThat(commonAnswerAfter(Duration.ofSeconds(11)).points()).isEqualTo(10);
    }

    @Test
    void aFastInvalidAnswerStaysZero() {
        Score score = speed.score(invalidAnswer(null, FAST));

        assertThat(score.points()).isZero();
        assertThat(score.bonuses()).isEmpty();
    }
}
