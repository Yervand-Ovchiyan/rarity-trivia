package com.ovchiyan.raritytrivia.unit.rarity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.rarity.FixedCutoffTiers;
import com.ovchiyan.raritytrivia.rarity.TierScore;

class FixedCutoffTiersTest {

    private final FixedCutoffTiers tiers = new FixedCutoffTiers();

    @Test
    void exactlyFifteenPercentIsCommonForTenPoints() {
        assertThat(tiers.tierFor(15.0)).isEqualTo(new TierScore(Tier.COMMON, 10));
    }

    @Test
    void justUnderFifteenPercentIsUncommon() {
        assertThat(tiers.tierFor(14.9).tier()).isEqualTo(Tier.UNCOMMON);
    }

    @Test
    void exactlyFivePercentIsUncommonForTwentyFivePoints() {
        assertThat(tiers.tierFor(5.0)).isEqualTo(new TierScore(Tier.UNCOMMON, 25));
    }

    @Test
    void justUnderFivePercentIsRare() {
        assertThat(tiers.tierFor(4.9).tier()).isEqualTo(Tier.RARE);
    }

    @Test
    void exactlyOnePercentIsRareForFiftyPoints() {
        assertThat(tiers.tierFor(1.0)).isEqualTo(new TierScore(Tier.RARE, 50));
    }

    @Test
    void justUnderOnePercentIsLegendaryForOneHundredPoints() {
        assertThat(tiers.tierFor(0.9)).isEqualTo(new TierScore(Tier.LEGENDARY, 100));
    }

    @Test
    void zeroPercentIsLegendary() {
        assertThat(tiers.tierFor(0.0).tier()).isEqualTo(Tier.LEGENDARY);
    }

    @Test
    void oneHundredPercentIsCommon() {
        assertThat(tiers.tierFor(100.0).tier()).isEqualTo(Tier.COMMON);
    }

    @Test
    void aNegativePercentIsRefused() {
        assertThatThrownBy(() -> tiers.tierFor(-0.1)).isInstanceOf(IllegalArgumentException.class);
    }
}
