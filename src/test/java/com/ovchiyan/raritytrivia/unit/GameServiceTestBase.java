package com.ovchiyan.raritytrivia.unit;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameService;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.ServiceTest;
import com.ovchiyan.raritytrivia.support.TestDataReset;
import com.ovchiyan.raritytrivia.support.TestSeed;

/**
 * Shared setup for the GameService unit tests. GameService comes from the
 * Spring context and the tests call only its public methods, so these tests
 * keep working when its insides change in version 2.
 */
@ServiceTest
abstract class GameServiceTestBase {

    @Autowired
    protected GameService gameService;

    @Autowired
    protected MutableClock clock;

    @Autowired
    private TestDataReset testDataReset;

    @BeforeEach
    void resetTestData() {
        testDataReset.reset();
    }

    /** Creates and starts a game in the Test category. Returns its id. */
    protected String startTestGame(GameMode mode) {
        String gameId = gameService.createGame(TestSeed.CATEGORY, mode).getId();
        gameService.startGame(gameId);
        return gameId;
    }

    protected String currentQuestionId(String gameId) {
        return gameService.getGame(gameId).getCurrentQuestion().getId();
    }

    protected AnswerResult answer(String gameId, String text) {
        return gameService.submitAnswer(gameId, text);
    }

    /** Answers the current question with the test seed answer for the tier, for example "RARE". */
    protected AnswerResult answerWithTier(String gameId, String tier) {
        return answer(gameId, TestSeed.answerFor(currentQuestionId(gameId), tier));
    }

    /** Answers with invalid text until the given question is current. Invalid answers change no counts. */
    protected void skipTo(String gameId, String questionId) {
        while (!currentQuestionId(gameId).equals(questionId)) {
            answer(gameId, TestSeed.INVALID_ANSWER);
        }
    }

    protected GameSession game(String gameId) {
        return gameService.getGame(gameId);
    }
}
