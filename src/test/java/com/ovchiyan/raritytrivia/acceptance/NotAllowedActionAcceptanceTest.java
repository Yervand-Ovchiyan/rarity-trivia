package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.support.TestSeed;

/** UC6 Try an action the game state does not allow. */
class NotAllowedActionAcceptanceTest extends AcceptanceTestBase {

    @Test
    void answerBeforeStartReturns409AndTheGameStaysNotStarted() {
        String gameId = api.createGame("Test", "CLASSIC").body().get("gameId").asString();

        GameApi.ApiResponse response = api.answer(gameId, "usa");

        assertThat(response.status()).isEqualTo(409);
        assertThat(response.body().get("detail").asString()).isNotBlank();
        assertThat(api.getGame(gameId).body().get("state").asString()).isEqualTo("NOT_STARTED");
    }

    @Test
    void startingAGameTwiceReturns409() {
        PlayedGame game = api.startTestGame("CLASSIC");

        assertThat(api.startGame(game.id()).status()).isEqualTo(409);
        assertThat(api.getGame(game.id()).body().get("currentQuestion").get("number").asInt()).isEqualTo(1);
    }

    @Test
    void answerAfterTheGameIsFinishedReturns409AndAddsNoAnswer() {
        PlayedGame game = api.startTestGame("CLASSIC");
        for (int i = 0; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            game.answer(TestSeed.INVALID_ANSWER);
        }

        GameApi.ApiResponse response = api.answer(game.id(), "usa");

        assertThat(response.status()).isEqualTo(409);
        assertThat(api.getGame(game.id()).body().get("answers").size()).isEqualTo(5);
    }

    @Test
    void startingAFinishedGameReturns409() {
        PlayedGame game = api.startTestGame("CLASSIC");
        for (int i = 0; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            game.answer(TestSeed.INVALID_ANSWER);
        }

        assertThat(api.startGame(game.id()).status()).isEqualTo(409);
    }
}
