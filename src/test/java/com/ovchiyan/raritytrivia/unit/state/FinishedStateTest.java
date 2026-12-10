package com.ovchiyan.raritytrivia.unit.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.state.FinishedState;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class FinishedStateTest {

    private final GameSession session = TestSessions.startedSession(new MutableClock());

    @BeforeEach
    void finishTheGame() {
        for (int i = 0; i < TestSessions.QUESTION_COUNT; i++) {
            session.answer(() -> TestSessions.invalidResult(session.getCurrentQuestion().getId()));
        }
    }

    @Test
    void aGameAfterItsLastAnswerIsInThisState() {
        assertThat(session.getStatus()).isEqualTo(GameStatus.FINISHED);
        assertThat(new FinishedState().hasCurrentQuestion()).isFalse();
    }

    @Test
    void startingAgainIsRefused() {
        assertThatThrownBy(session::start)
                .isInstanceOf(GameStateException.class)
                .hasMessage("This game is finished. Create a new game to play again.");
    }

    @Test
    void anAnswerIsRefusedBeforeAnyScoringRuns() {
        int[] scoringRuns = {0};

        assertThatThrownBy(() -> session.answer(() -> {
            scoringRuns[0]++;
            return TestSessions.invalidResult("q1");
        }))
                .isInstanceOf(GameStateException.class)
                .hasMessage("This game is finished. It does not take more answers.");
        assertThat(scoringRuns[0]).isZero();
        assertThat(session.getAnswers()).hasSize(5);
    }

    @Test
    void theSummaryCanStillBeRead() {
        assertThat(session.getAnswers()).hasSize(5);
        assertThat(session.getTotalScore()).isZero();
        assertThat(session.getCurrentQuestion()).isNull();
    }
}
