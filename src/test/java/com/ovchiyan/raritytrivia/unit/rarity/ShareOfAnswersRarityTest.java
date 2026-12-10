package com.ovchiyan.raritytrivia.unit.rarity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.rarity.ShareOfAnswersRarity;

class ShareOfAnswersRarityTest {

    private final ShareOfAnswersRarity rarity = new ShareOfAnswersRarity();

    @Test
    void percentIsTheAnswersShareOfTheTotal() {
        assertThat(rarity.percent(25, 200)).isEqualTo(12.5);
    }

    @Test
    void percentIsRoundedToOneDecimalPlace() {
        // 26 of 201 is 12.935...
        assertThat(rarity.percent(26, 201)).isEqualTo(12.9);
    }

    @Test
    void anExactHalfRoundsUp() {
        // 1 of 16 is exactly 6.25.
        assertThat(rarity.percent(1, 16)).isEqualTo(6.3);
    }

    @Test
    void justUnderOnePercentCanRoundUpToOnePercent() {
        // 2 of 201 is 0.995..., so the shown percent is 1.0.
        assertThat(rarity.percent(2, 201)).isEqualTo(1.0);
    }

    @Test
    void anAnswerNobodyGaveIsZeroPercent() {
        assertThat(rarity.percent(0, 200)).isEqualTo(0.0);
    }

    @Test
    void aQuestionWithNoAnswersYetIsZeroPercent() {
        assertThat(rarity.percent(0, 0)).isEqualTo(0.0);
    }

    @Test
    void theOnlyAnswerGivenIsOneHundredPercent() {
        assertThat(rarity.percent(7, 7)).isEqualTo(100.0);
    }
}
