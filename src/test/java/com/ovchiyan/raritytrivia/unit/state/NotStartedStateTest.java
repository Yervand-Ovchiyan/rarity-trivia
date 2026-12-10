package com.ovchiyan.raritytrivia.unit.state;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameStateException;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.game.state.NotStartedState;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class NotStartedStateTest {

    private final MutableClock clock = new MutableClock();
    private final GameSession session = TestSessions.newSession(clock);

    @Test
    void aNewSessionStartsInThisState() {
        assertThat(session.getStatus()).isEqualTo(GameStatus.NOT_STARTED);
        assertThat(new NotStartedState().status()).isEqualTo(GameStatus.NOT_STARTED);
    }

    @Test
    void thereIsNoCurrentQuestionBeforeTheStart() {
        assertThat(session.getCurrentQuestion()).isNull();
    }

    @Test
    void startMovesTheGameToInProgressOnQuestionOne() {
        session.start();

        assertThat(session.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(session.getCurrentQuestion().getId()).isEqualTo("q1");
        assertThat(session.getCurrentQuestionNumber()).isEqualTo(1);
    }

    @Test
    void startSendsQuestionOneAtThatMoment() {
        session.start();
        clock.advance(Duration.ofSeconds(4));

        assertThat(session.timeSinceQuestionSent()).isEqualTo(Duration.ofSeconds(4));
    }

    @Test
    void anAnswerIsRefusedBeforeAnyScoringRuns() {
        int[] scoringRuns = {0};

        assertThatThrownBy(() -> session.answer(() -> {
            scoringRuns[0]++;
            return TestSessions.invalidResult("q1");
        }))
                .isInstanceOf(GameStateException.class)
                .hasMessage("This game has not started yet. Start it before you answer.");
        assertThat(scoringRuns[0]).isZero();
        assertThat(session.getAnswers()).isEmpty();
    }
}
