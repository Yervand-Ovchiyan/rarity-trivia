package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;

/** UC2 Start a game. */
class StartGameAcceptanceTest extends AcceptanceTestBase {

    @Test
    void startingAGameMovesItToInProgressAndSendsQuestionOneOfFive() {
        String gameId = api.createGame("Test", "CLASSIC").body().get("gameId").asString();

        GameApi.ApiResponse response = api.startGame(gameId);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().get("gameId").asString()).isEqualTo(gameId);
        assertThat(response.body().get("state").asString()).isEqualTo("IN_PROGRESS");
        JsonNode question = response.body().get("question");
        assertThat(question.get("number").asInt()).isEqualTo(1);
        assertThat(question.get("total").asInt()).isEqualTo(5);
        assertThat(question.get("questionId").asString()).startsWith("test-");
        assertThat(question.get("text").asString()).isNotBlank();
    }

    @Test
    void aGameUsesFiveDifferentQuestionsFromItsCategory() {
        PlayedGame game = api.startTestGame("CLASSIC");
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            seen.add(game.currentQuestionId());
            game.answer(TestSeed.INVALID_ANSWER);
        }
        assertThat(seen).containsExactlyInAnyOrder(
                "test-north-america", "test-africa", "test-element", "test-planet", "test-rainbow");
    }

    @Test
    void startingAnUnknownGameIdReturns404() {
        GameApi.ApiResponse response = api.startGame("no-such-game");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.body().get("detail").asString()).contains("no-such-game");
    }

    @Test
    void readingAnUnknownGameIdReturns404() {
        assertThat(api.getGame("no-such-game").status()).isEqualTo(404);
    }
}
