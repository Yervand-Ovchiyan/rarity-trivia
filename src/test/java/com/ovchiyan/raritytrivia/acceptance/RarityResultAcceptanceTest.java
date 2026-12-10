package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;

/** UC4 See the rarity result. */
class RarityResultAcceptanceTest extends AcceptanceTestBase {

    @Test
    void everyTierCanBeReachedWithTheRightPercentAndBasePoints() {
        PlayedGame game = api.startTestGame("CLASSIC");

        for (String tier : List.of("COMMON", "UNCOMMON", "RARE", "LEGENDARY")) {
            JsonNode result = game.answerWithTier(tier);

            assertThat(result.get("tier").asString()).isEqualTo(tier);
            assertThat(result.get("rarityPercent").asDouble()).isEqualTo(TestSeed.PERCENT_BY_TIER.get(tier));
            assertThat(result.get("basePoints").asInt()).isEqualTo(TestSeed.BASE_POINTS_BY_TIER.get(tier));
        }
    }

    @Test
    void theAnswerResultHasEveryFieldThePageNeeds() {
        PlayedGame game = api.startTestGame("CLASSIC");

        String rareAnswer = TestSeed.answerFor(game.currentQuestionId(), "RARE");

        JsonNode result = game.answer(rareAnswer);

        assertThat(result.get("typed").asString()).isEqualTo(rareAnswer);
        assertThat(result.get("valid").asBoolean()).isTrue();
        assertThat(result.get("matchedAnswer").asString()).isEqualTo(rareAnswer);
        assertThat(result.get("rarityPercent").asDouble()).isEqualTo(3.0);
        assertThat(result.get("tier").asString()).isEqualTo("RARE");
        assertThat(result.get("basePoints").asInt()).isEqualTo(50);
        assertThat(result.get("bonuses").isArray()).isTrue();
        assertThat(result.get("points").asInt()).isEqualTo(50);
        assertThat(result.get("totalScore").asInt()).isEqualTo(50);
        assertThat(result.get("state").asString()).isEqualTo("IN_PROGRESS");
        assertThat(result.get("nextQuestion").get("number").asInt()).isEqualTo(2);
        assertThat(result.get("nextQuestion").get("total").asInt()).isEqualTo(5);
    }
}
