package com.ovchiyan.raritytrivia.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.Tier;
import com.ovchiyan.raritytrivia.support.TestSeed;

/** Rarity percent, tiers, base points, and count updates. */
class GameServiceRarityTest extends GameServiceTestBase {

    @Test
    void eachTierHasItsPercentAndBasePoints() {
        String gameId = startTestGame(GameMode.CLASSIC);

        for (String tier : List.of("COMMON", "UNCOMMON", "RARE", "LEGENDARY")) {
            AnswerResult result = answerWithTier(gameId, tier);

            assertThat(result.tier()).isEqualTo(Tier.valueOf(tier));
            assertThat(result.rarityPercent()).isEqualTo(TestSeed.PERCENT_BY_TIER.get(tier));
            assertThat(result.basePoints()).isEqualTo(TestSeed.BASE_POINTS_BY_TIER.get(tier));
        }
    }

    @Test
    void anAnswerNobodyGaveBeforeIsLegendaryAtZeroPercent() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.PLANET);

        AnswerResult result = answer(gameId, "Neptune");

        assertThat(result.rarityPercent()).isEqualTo(0.0);
        assertThat(result.tier()).isEqualTo(Tier.LEGENDARY);
    }

    @Test
    void rarityUsesTheCountsFromBeforeTheAnswerAndTheCountThenGoesUpByOne() {
        String first = startTestGame(GameMode.CLASSIC);
        skipTo(first, TestSeed.AFRICA);
        assertThat(answer(first, "Kenya").rarityPercent()).isEqualTo(12.5);

        // Kenya is now 26 of 201.
        String second = startTestGame(GameMode.CLASSIC);
        skipTo(second, TestSeed.AFRICA);
        assertThat(answer(second, "Kenya").rarityPercent()).isEqualTo(12.9);
    }

    @Test
    void anInvalidAnswerDoesNotChangeTheCounts() {
        String first = startTestGame(GameMode.CLASSIC);
        skipTo(first, TestSeed.AFRICA);
        answer(first, "France");

        String second = startTestGame(GameMode.CLASSIC);
        skipTo(second, TestSeed.AFRICA);
        assertThat(answer(second, "Kenya").rarityPercent()).isEqualTo(12.5);
    }

    @Test
    void theTierComesFromThePercentAfterRoundingToOneDecimal() {
        String first = startTestGame(GameMode.CLASSIC);
        skipTo(first, TestSeed.NORTH_AMERICA);
        assertThat(answer(first, "Belize").tier()).isEqualTo(Tier.LEGENDARY);

        // Belize is now 2 of 201, which is 0.995 percent. Rounded it shows 1.0, so the tier is Rare.
        String second = startTestGame(GameMode.CLASSIC);
        skipTo(second, TestSeed.NORTH_AMERICA);
        AnswerResult result = answer(second, "Belize");
        assertThat(result.rarityPercent()).isEqualTo(1.0);
        assertThat(result.tier()).isEqualTo(Tier.RARE);
    }
}
