package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;

/** UC5 Finish and see the total. */
class FinishGameAcceptanceTest extends AcceptanceTestBase {

    @Test
    void aFullClassicGameReturnsTheRightTotal() {
        PlayedGame game = api.startTestGame("CLASSIC");

        game.answerWithTier("COMMON");
        game.answerWithTier("UNCOMMON");
        game.answerWithTier("RARE");
        game.answerWithTier("LEGENDARY");
        JsonNode last = game.answer(TestSeed.INVALID_ANSWER);

        // 10 + 25 + 50 + 100 + 0
        assertThat(last.get("totalScore").asInt()).isEqualTo(185);
        JsonNode summary = api.getGame(game.id()).body();
        assertThat(summary.get("state").asString()).isEqualTo("FINISHED");
        assertThat(summary.get("totalScore").asInt()).isEqualTo(185);
    }

    @Test
    void theFifthAnswerFinishesTheGameWithNoNextQuestion() {
        PlayedGame game = api.startTestGame("CLASSIC");
        for (int i = 1; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            assertThat(game.answer(TestSeed.INVALID_ANSWER).get("state").asString()).isEqualTo("IN_PROGRESS");
        }

        JsonNode fifth = game.answer(TestSeed.INVALID_ANSWER);

        assertThat(fifth.get("state").asString()).isEqualTo("FINISHED");
        assertThat(fifth.get("nextQuestion").isNull()).isTrue();
    }

    @Test
    void theSummaryListsEveryAnswerWithItsTierAndPoints() {
        PlayedGame game = api.startTestGame("CLASSIC");
        String firstQuestion = game.currentQuestionId();
        game.answerWithTier("LEGENDARY");
        for (int i = 1; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            game.answer(TestSeed.INVALID_ANSWER);
        }

        JsonNode answers = api.getGame(game.id()).body().get("answers");

        assertThat(answers.size()).isEqualTo(5);
        JsonNode firstRow = answers.get(0);
        assertThat(firstRow.get("number").asInt()).isEqualTo(1);
        assertThat(firstRow.get("matchedAnswer").asString()).isEqualTo(TestSeed.answerFor(firstQuestion, "LEGENDARY"));
        assertThat(firstRow.get("tier").asString()).isEqualTo("LEGENDARY");
        assertThat(firstRow.get("points").asInt()).isEqualTo(100);
        assertThat(answers.get(4).get("valid").asBoolean()).isFalse();
        assertThat(answers.get(4).get("points").asInt()).isZero();
    }
}
