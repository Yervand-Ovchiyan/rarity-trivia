package com.ovchiyan.raritytrivia.unit.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameSessionBuilder;
import com.ovchiyan.raritytrivia.game.GameStatus;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestSessions;

class GameSessionBuilderTest {

    private final GameSessionBuilder builder = TestSessions.validBuilder(new MutableClock());

    private void assertBuildFails(String message) {
        assertThatThrownBy(builder::build).isInstanceOf(IllegalStateException.class).hasMessage(message);
    }

    @Test
    void buildsAValidSessionReadyToStart() {
        GameSession session = builder.mode(GameMode.COMBO).build();

        assertThat(session.getId()).isNotBlank();
        assertThat(session.getCategory()).isEqualTo("Test");
        assertThat(session.getMode()).isEqualTo(GameMode.COMBO);
        assertThat(session.getQuestionCount()).isEqualTo(5);
        assertThat(session.getStatus()).isEqualTo(GameStatus.NOT_STARTED);
        assertThat(session.getTotalScore()).isZero();
        assertThat(session.getStreak()).isZero();
    }

    @Test
    void eachBuildGivesANewId() {
        assertThat(builder.build().getId()).isNotEqualTo(builder.build().getId());
    }

    @Test
    void aMissingCategoryIsRefused() {
        builder.category(null);
        assertBuildFails("A game needs a category.");
    }

    @Test
    void aBlankCategoryIsRefused() {
        builder.category("  ");
        assertBuildFails("A game needs a category.");
    }

    @Test
    void aMissingModeIsRefused() {
        builder.mode(null);
        assertBuildFails("A game needs a mode.");
    }

    @Test
    void aQuestionCountOfZeroIsRefused() {
        builder.questionCount(0).questions(List.of());
        assertBuildFails("A game needs at least 1 question.");
    }

    @Test
    void tooFewQuestionsAreRefused() {
        builder.questions(TestSessions.questions(4));
        assertBuildFails("A game needs exactly 5 questions, but 4 were given.");
    }

    @Test
    void missingQuestionsAreRefused() {
        builder.questions(null);
        assertBuildFails("A game needs exactly 5 questions, but 0 were given.");
    }

    @Test
    void theSameQuestionTwiceIsRefused() {
        List<Question> four = TestSessions.questions(4);
        builder.questions(List.of(four.get(0), four.get(1), four.get(2), four.get(3), four.get(0)));
        assertBuildFails("A game cannot use the same question twice.");
    }

    @Test
    void aMissingScoringStackIsRefused() {
        builder.scoreRule(null);
        assertBuildFails("A game needs a scoring stack.");
    }

    @Test
    void aMissingClockIsRefused() {
        builder.clock(null);
        assertBuildFails("A game needs a clock.");
    }
}
