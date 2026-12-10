package com.ovchiyan.raritytrivia.support;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameSession;
import com.ovchiyan.raritytrivia.game.GameSessionBuilder;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.scoring.BaseScore;

/** Builds sessions and answer results for unit tests that need no Spring context or database. */
public final class TestSessions {

    public static final int QUESTION_COUNT = 5;

    private TestSessions() {
    }

    /** Questions q1 to qN, made in memory and never saved. */
    public static List<Question> questions(int count) {
        List<Question> questions = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            questions.add(new Question("q" + i, "Test", "Question " + i));
        }
        return questions;
    }

    /** A valid builder for a Classic game of 5 questions. Tests change one part to check it. */
    public static GameSessionBuilder validBuilder(Clock clock) {
        return new GameSessionBuilder()
                .category("Test")
                .mode(GameMode.CLASSIC)
                .questionCount(QUESTION_COUNT)
                .questions(questions(QUESTION_COUNT))
                .scoreRule(new BaseScore())
                .clock(clock);
    }

    public static GameSession newSession(Clock clock) {
        return validBuilder(clock).build();
    }

    public static GameSession startedSession(Clock clock) {
        GameSession session = newSession(clock);
        session.start();
        return session;
    }

    /** An invalid answer result, the simplest result a state can record. */
    public static AnswerResult invalidResult(String questionId) {
        return new AnswerResult(questionId, "Question", "nope", false, null, null, null, 0, List.of(), 0, 0);
    }
}
