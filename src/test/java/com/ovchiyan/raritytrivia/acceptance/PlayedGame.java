package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;

/**
 * One started game seen from the outside. It remembers the current question,
 * so a test can say "answer this question with a Rare answer" no matter which
 * order the random source put the questions in.
 */
class PlayedGame {

    private final GameApi api;
    private final String gameId;
    private JsonNode currentQuestion;

    PlayedGame(GameApi api, String gameId, JsonNode firstQuestion) {
        this.api = api;
        this.gameId = gameId;
        this.currentQuestion = firstQuestion;
    }

    String id() {
        return gameId;
    }

    String currentQuestionId() {
        return currentQuestion.get("questionId").asString();
    }

    /** Sends an answer, checks for HTTP 200, and returns the answer result. */
    JsonNode answer(String text) {
        GameApi.ApiResponse response = api.answer(gameId, text);
        assertThat(response.status()).as("answer '%s'", text).isEqualTo(200);
        currentQuestion = response.body().get("nextQuestion");
        return response.body();
    }

    /** Answers the current question with the test seed answer for the given tier, for example "RARE". */
    JsonNode answerWithTier(String tier) {
        return answer(TestSeed.answerFor(currentQuestionId(), tier));
    }

    /** Answers with invalid text until the given question is current. Invalid answers change no counts. */
    void skipTo(String questionId) {
        while (!currentQuestionId().equals(questionId)) {
            answer(TestSeed.INVALID_ANSWER);
        }
    }
}
