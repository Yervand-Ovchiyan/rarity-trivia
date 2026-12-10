package com.ovchiyan.raritytrivia.unit.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.state.InProgressState;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class InProgressStateTest {

    private final MutableClock clock = new MutableClock();
    private final GameSession session = TestSessions.startedSession(clock);

    private AnswerResult answerOnce() {
        return session.answer(() -> TestSessions.invalidResult(session.getCurrentQuestion().getId()));
    }

    @Test
    void aStartedSessionIsInThisState() {
        assertThat(session.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(new InProgressState().hasCurrentQuestion()).isTrue();
    }

    @Test
    void startingAgainIsRefused() {
        assertThatThrownBy(session::start)
                .isInstanceOf(GameStateException.class)
                .hasMessage("This game has already started.");
        assertThat(session.getCurrentQuestionNumber()).isEqualTo(1);
    }

    @Test
    void anAnswerRunsTheScoringAndRecordsItsResult() {
        AnswerResult result = answerOnce();

        assertThat(result.questionId()).isEqualTo("q1");
        assertThat(session.getAnswers()).containsExactly(result);
    }

    @Test
    void anAnswerMovesToTheNextQuestionAndSendsItThen() {
        clock.advance(Duration.ofSeconds(7));

        answerOnce();

        assertThat(session.getCurrentQuestion().getId()).isEqualTo("q2");
        assertThat(session.timeSinceQuestionSent()).isEqualTo(Duration.ZERO);
    }

    @Test
    void theGameStaysInProgressUntilTheLastQuestion() {
        for (int i = 1; i < TestSessions.QUESTION_COUNT; i++) {
            answerOnce();
            assertThat(session.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        }
    }

    @Test
    void theLastAnswerFinishesTheGame() {
        for (int i = 0; i < TestSessions.QUESTION_COUNT; i++) {
            answerOnce();
        }

        assertThat(session.getStatus()).isEqualTo(GameStatus.FINISHED);
        assertThat(session.getCurrentQuestion()).isNull();
        assertThat(session.getAnswers()).hasSize(5);
    }
}
