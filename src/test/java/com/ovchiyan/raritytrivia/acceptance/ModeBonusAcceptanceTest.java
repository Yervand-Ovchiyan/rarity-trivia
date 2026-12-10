package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/**
 * UC3 Answer a question: the bonuses each mode adds.
 * The test clock stands still unless a test moves it, so an answer with no
 * clock move arrives 0 seconds after its question.
 */
class ModeBonusAcceptanceTest extends AcceptanceTestBase {

    @Test
    void streakModeGivesTheBonusOnTheSecondRareOrLegendaryInARowNotTheFirst() {
        PlayedGame game = api.startTestGame("STREAK");

        JsonNode first = game.answerWithTier("RARE");
        assertThat(first.get("points").asInt()).isEqualTo(50);
        assertThat(first.get("bonuses").size()).isZero();

        JsonNode second = game.answerWithTier("LEGENDARY");
        assertThat(second.get("basePoints").asInt()).isEqualTo(100);
        assertBonus(second, 0, "STREAK", 50);
        assertThat(second.get("points").asInt()).isEqualTo(150);
    }

    @Test
    void streakModeGivesNoBonusAfterACommonAnswer() {
        PlayedGame game = api.startTestGame("STREAK");
        game.answerWithTier("COMMON");

        JsonNode rare = game.answerWithTier("RARE");

        assertThat(rare.get("bonuses").size()).isZero();
        assertThat(rare.get("points").asInt()).isEqualTo(50);
    }

    @Test
    void speedModeGivesTheBonusAtNineSecondsAndNotAtElevenSeconds() {
        PlayedGame game = api.startTestGame("SPEED");

        clock.advance(Duration.ofSeconds(9));
        JsonNode fast = game.answerWithTier("COMMON");
        assertBonus(fast, 0, "SPEED", 20);
        assertThat(fast.get("points").asInt()).isEqualTo(30);

        clock.advance(Duration.ofSeconds(11));
        JsonNode slow = game.answerWithTier("COMMON");
        assertThat(slow.get("bonuses").size()).isZero();
        assertThat(slow.get("points").asInt()).isEqualTo(10);
    }

    @Test
    void comboStacksStreakAndSpeedBonusesForA170PointLegendary() {
        PlayedGame game = api.startTestGame("COMBO");

        JsonNode rare = game.answerWithTier("RARE");
        assertThat(rare.get("points").asInt()).isEqualTo(70);

        JsonNode legendary = game.answerWithTier("LEGENDARY");
        assertThat(legendary.get("basePoints").asInt()).isEqualTo(100);
        assertBonus(legendary, 0, "STREAK", 50);
        assertBonus(legendary, 1, "SPEED", 20);
        assertThat(legendary.get("points").asInt()).isEqualTo(170);
        assertThat(legendary.get("totalScore").asInt()).isEqualTo(240);
    }

    @Test
    void classicModeGivesNoBonusesEvenForAFastRareStreak() {
        PlayedGame game = api.startTestGame("CLASSIC");
        game.answerWithTier("RARE");

        JsonNode legendary = game.answerWithTier("LEGENDARY");

        assertThat(legendary.get("bonuses").size()).isZero();
        assertThat(legendary.get("points").asInt()).isEqualTo(100);
    }

    private static void assertBonus(JsonNode result, int index, String name, int points) {
        JsonNode bonus = result.get("bonuses").get(index);
        assertThat(bonus.get("name").asString()).isEqualTo(name);
        assertThat(bonus.get("points").asInt()).isEqualTo(points);
    }
}
