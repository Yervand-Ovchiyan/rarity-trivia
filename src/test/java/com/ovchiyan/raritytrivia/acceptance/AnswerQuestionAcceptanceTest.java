package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;

/**
 * UC3 Answer a question: cleanup, matching, and counts.
 * Counts are not in the API, so the count tests read them through the rarity
 * percent of a later answer to the same question.
 */
class AnswerQuestionAcceptanceTest extends AcceptanceTestBase {

    @Test
    void usaMatchesUnitedStates() {
        PlayedGame game = api.startTestGame("CLASSIC");
        game.skipTo(TestSeed.NORTH_AMERICA);

        JsonNode result = game.answer("usa");

        assertThat(result.get("valid").asBoolean()).isTrue();
        assertThat(result.get("typed").asString()).isEqualTo("usa");
        assertThat(result.get("matchedAnswer").asString()).isEqualTo("United States");
        assertThat(result.get("tier").asString()).isEqualTo("COMMON");
    }

    @Test
    void anAnswerTypedWithoutTheAccentMatchesTheAccentedName() {
        PlayedGame game = api.startTestGame("CLASSIC");
        game.skipTo(TestSeed.AFRICA);

        JsonNode result = game.answer("cote d'ivoire");

        assertThat(result.get("valid").asBoolean()).isTrue();
        assertThat(result.get("matchedAnswer").asString()).isEqualTo("Côte d'Ivoire");
    }

    @Test
    void anAccentedAnswerWithCapitalsExtraSpacesAndACurlyApostropheMatches() {
        PlayedGame game = api.startTestGame("CLASSIC");
        game.skipTo(TestSeed.AFRICA);

        JsonNode result = game.answer("  CÔTE   D’IVOIRE ");

        assertThat(result.get("valid").asBoolean()).isTrue();
        assertThat(result.get("matchedAnswer").asString()).isEqualTo("Côte d'Ivoire");
    }

    @Test
    void franceForAnAfricaQuestionScoresZeroAndTheCountsDoNotChange() {
        PlayedGame first = api.startTestGame("CLASSIC");
        first.skipTo(TestSeed.AFRICA);

        JsonNode result = first.answer("France");

        assertThat(result.get("valid").asBoolean()).isFalse();
        assertThat(result.get("matchedAnswer").isNull()).isTrue();
        assertThat(result.get("tier").isNull()).isTrue();
        assertThat(result.get("rarityPercent").isNull()).isTrue();
        assertThat(result.get("points").asInt()).isZero();
        assertThat(result.get("bonuses").size()).isZero();

        // Kenya is 25 of 200. If France had changed any count, this would not be 12.5.
        PlayedGame second = api.startTestGame("CLASSIC");
        second.skipTo(TestSeed.AFRICA);
        assertThat(second.answer("Kenya").get("rarityPercent").asDouble()).isEqualTo(12.5);
    }

    @Test
    void aValidAnswerRaisesItsCountByOne() {
        PlayedGame first = api.startTestGame("CLASSIC");
        first.skipTo(TestSeed.AFRICA);
        assertThat(first.answer("Kenya").get("rarityPercent").asDouble()).isEqualTo(12.5);

        // Now Kenya is 26 of 201, which is 12.9 percent.
        PlayedGame second = api.startTestGame("CLASSIC");
        second.skipTo(TestSeed.AFRICA);
        assertThat(second.answer("Kenya").get("rarityPercent").asDouble()).isEqualTo(12.9);
    }

    @Test
    void blankAnswerReturns400AndTheQuestionStaysTheSame() {
        PlayedGame game = api.startTestGame("CLASSIC");

        GameApi.ApiResponse response = api.answer(game.id(), "   ");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.body().get("detail").asString()).contains("answer");
        JsonNode summary = api.getGame(game.id()).body();
        assertThat(summary.get("answers").size()).isZero();
        assertThat(summary.get("currentQuestion").get("number").asInt()).isEqualTo(1);
    }

    @Test
    void answerToAnUnknownGameIdReturns404() {
        assertThat(api.answer("no-such-game", "kenya").status()).isEqualTo(404);
    }
}
