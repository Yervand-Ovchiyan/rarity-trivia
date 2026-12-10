package com.ovchiyan.raritytrivia.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameNotFoundException;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.UnknownCategoryException;
import com.ovchiyan.raritytrivia.support.TestSeed;

/** Creating, starting, and finishing games, and the actions each state refuses. */
class GameServiceLifecycleTest extends GameServiceTestBase {

    @Test
    void categoriesAreTheSeedCategoriesThenMixed() {
        assertThat(gameService.getCategories()).containsExactly("Test", "Mixed");
    }

    @Test
    void aNewGameIsNotStartedAndHasFiveQuestions() {
        GameSession session = gameService.createGame(TestSeed.CATEGORY, GameMode.SPEED);

        assertThat(session.getStatus()).isEqualTo(GameStatus.NOT_STARTED);
        assertThat(session.getMode()).isEqualTo(GameMode.SPEED);
        assertThat(session.getQuestionCount()).isEqualTo(5);
        assertThat(session.getCurrentQuestion()).isNull();
    }

    @Test
    void aMixedGameAlsoHasFiveQuestions() {
        assertThat(gameService.createGame("Mixed", GameMode.CLASSIC).getQuestionCount()).isEqualTo(5);
    }

    @Test
    void anUnknownCategoryIsRefused() {
        assertThatThrownBy(() -> gameService.createGame("Cooking", GameMode.CLASSIC))
                .isInstanceOf(UnknownCategoryException.class);
    }

    @Test
    void startingAGameMovesItToInProgressOnQuestionOne() {
        String gameId = gameService.createGame(TestSeed.CATEGORY, GameMode.CLASSIC).getId();

        GameSession session = gameService.startGame(gameId);

        assertThat(session.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(session.getCurrentQuestionNumber()).isEqualTo(1);
        assertThat(session.getCurrentQuestion()).isNotNull();
    }

    @Test
    void answeringBeforeStartIsRefused() {
        String gameId = gameService.createGame(TestSeed.CATEGORY, GameMode.CLASSIC).getId();

        assertThatThrownBy(() -> gameService.submitAnswer(gameId, "usa")).isInstanceOf(GameStateException.class);
        assertThat(game(gameId).getStatus()).isEqualTo(GameStatus.NOT_STARTED);
    }

    @Test
    void startingTwiceIsRefused() {
        String gameId = startTestGame(GameMode.CLASSIC);

        assertThatThrownBy(() -> gameService.startGame(gameId)).isInstanceOf(GameStateException.class);
    }

    @Test
    void theFifthAnswerFinishesTheGame() {
        String gameId = startTestGame(GameMode.CLASSIC);
        for (int i = 1; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            answer(gameId, TestSeed.INVALID_ANSWER);
            assertThat(game(gameId).getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        }

        answer(gameId, TestSeed.INVALID_ANSWER);

        assertThat(game(gameId).getStatus()).isEqualTo(GameStatus.FINISHED);
        assertThat(game(gameId).getCurrentQuestion()).isNull();
        assertThat(game(gameId).getAnswers()).hasSize(5);
    }

    @Test
    void answeringAndStartingAfterTheEndAreRefused() {
        String gameId = startTestGame(GameMode.CLASSIC);
        for (int i = 0; i < TestSeed.QUESTIONS_PER_GAME; i++) {
            answer(gameId, TestSeed.INVALID_ANSWER);
        }

        assertThatThrownBy(() -> gameService.submitAnswer(gameId, "usa")).isInstanceOf(GameStateException.class);
        assertThatThrownBy(() -> gameService.startGame(gameId)).isInstanceOf(GameStateException.class);
        assertThat(game(gameId).getAnswers()).hasSize(5);
    }

    @Test
    void anUnknownGameIdIsNotFound() {
        assertThatThrownBy(() -> gameService.getGame("no-such-game")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> gameService.startGame("no-such-game")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> gameService.submitAnswer("no-such-game", "usa"))
                .isInstanceOf(GameNotFoundException.class);
    }
}
