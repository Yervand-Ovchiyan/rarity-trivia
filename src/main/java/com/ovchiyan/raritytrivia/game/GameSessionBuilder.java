package com.ovchiyan.raritytrivia.game;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.scoring.ScoreRule;

/**
 * Pattern: Builder (builder).
 * Collects a game's settings one call at a time, then builds a GameSession that is ready to start.
 * Why: a session has many parts, and build() checks they fit together before any game exists.
 */
public class GameSessionBuilder {

    private String category;
    private GameMode mode;
    private int questionCount;
    private List<Question> questions;
    private ScoreRule scoreRule;
    private Clock clock;

    public GameSessionBuilder category(String category) {
        this.category = category;
        return this;
    }

    public GameSessionBuilder mode(GameMode mode) {
        this.mode = mode;
        return this;
    }

    public GameSessionBuilder questionCount(int questionCount) {
        this.questionCount = questionCount;
        return this;
    }

    public GameSessionBuilder questions(List<Question> questions) {
        this.questions = questions;
        return this;
    }

    public GameSessionBuilder scoreRule(ScoreRule scoreRule) {
        this.scoreRule = scoreRule;
        return this;
    }

    public GameSessionBuilder clock(Clock clock) {
        this.clock = clock;
        return this;
    }

    /** Builds the session with a new id, or throws IllegalStateException that names the missing or wrong part. */
    public GameSession build() {
        check(category != null && !category.isBlank(), "A game needs a category.");
        check(mode != null, "A game needs a mode.");
        check(questionCount > 0, "A game needs at least 1 question.");
        check(questions != null && questions.size() == questionCount, "A game needs exactly " + questionCount
                + " questions, but " + (questions == null ? 0 : questions.size()) + " were given.");
        check(questions.stream().map(Question::getId).distinct().count() == questionCount,
                "A game cannot use the same question twice.");
        check(scoreRule != null, "A game needs a scoring stack.");
        check(clock != null, "A game needs a clock.");
        return new GameSession(UUID.randomUUID().toString(), category, mode, questions, scoreRule, clock);
    }

    private static void check(boolean valid, String message) {
        if (!valid) {
            throw new IllegalStateException(message);
        }
    }
}
