package com.ovchiyan.raritytrivia.unit.scoring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.scoring.Score;

class ScoreTest {

    @Test
    void aBaseScoreHasItsBasePointsAndNoBonuses() {
        assertThat(Score.base(25)).isEqualTo(new Score(25, List.of(), 25));
    }

    @Test
    void withBonusListsTheBonusAndAddsItsPoints() {
        Score score = Score.base(50).withBonus(new Bonus("STREAK", 25)).withBonus(new Bonus("SPEED", 20));

        assertThat(score.basePoints()).isEqualTo(50);
        assertThat(score.bonuses()).containsExactly(new Bonus("STREAK", 25), new Bonus("SPEED", 20));
        assertThat(score.points()).isEqualTo(95);
    }

    @Test
    void withBonusLeavesTheOldScoreUnchanged() {
        Score base = Score.base(50);

        base.withBonus(new Bonus("SPEED", 20));

        assertThat(base.points()).isEqualTo(50);
        assertThat(base.bonuses()).isEmpty();
    }

    @Test
    void theBonusListCannotBeChangedFromOutside() {
        Score score = Score.base(10).withBonus(new Bonus("SPEED", 20));

        assertThatThrownBy(() -> score.bonuses().add(new Bonus("STREAK", 5)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
