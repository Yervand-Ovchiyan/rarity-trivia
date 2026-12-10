package com.ovchiyan.raritytrivia.game;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.ovchiyan.raritytrivia.game.state.GameState;
import com.ovchiyan.raritytrivia.game.state.NotStartedState;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.scoring.ScoreRule;

/**
 * Pattern: State (context).
 * One game in memory, built by GameSessionBuilder. Its current state decides which actions are allowed.
 * Why: start and answer go to the state object, so this class has no if statements on a status.
 */
public class GameSession {

    private final String id;
    private final String category;
    private final GameMode mode;
    private final List<Question> questions;
    private final ScoreRule scoreRule;
    private final Clock clock;
    private final List<AnswerResult> answers = new ArrayList<>();

    private GameState state = new NotStartedState();
    private int currentIndex;
    private Instant questionSentAt;
    private int totalScore;
    private int streak;

    /** Only GameSessionBuilder calls this, after it checks the values. */
    GameSession(String id, String category, GameMode mode, List<Question> questions, ScoreRule scoreRule,
            Clock clock) {
        this.id = id;
        this.category = category;
        this.mode = mode;
        this.questions = List.copyOf(questions);
        this.scoreRule = scoreRule;
        this.clock = clock;
    }

    // Actions. The current state decides whether each one is allowed.

    public void start() {
        state.start(this);
    }

    /** Runs the scoring for one answer if the current state allows it. */
    public AnswerResult answer(Supplier<AnswerResult> scoring) {
        return state.answer(this, scoring);
    }

    // Changes made by the state classes and the listeners. They are public because those
    // classes live in the game.state and events packages.

    public void changeState(GameState newState) {
        this.state = newState;
    }

    /** Records when the current question was sent. The speed bonus counts from this moment. */
    public void sendCurrentQuestion() {
        questionSentAt = clock.instant();
    }

    public void addAnswer(AnswerResult answer) {
        answers.add(answer);
    }

    public void moveToNextQuestion() {
        currentIndex++;
    }

    public boolean hasMoreQuestions() {
        return currentIndex < questions.size();
    }

    public void addPoints(int points) {
        totalScore += points;
    }

    public void extendStreak() {
        streak++;
    }

    public void resetStreak() {
        streak = 0;
    }

    // Reads.

    /** The question the player has to answer now, or null if the game is not in progress. */
    public Question getCurrentQuestion() {
        return state.hasCurrentQuestion() ? questions.get(currentIndex) : null;
    }

    /** The number shown to the player, starting at 1. */
    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public int getQuestionCount() {
        return questions.size();
    }

    /** The result of the previous answer, or null before the first answer. */
    public AnswerResult getLastAnswer() {
        return answers.isEmpty() ? null : answers.get(answers.size() - 1);
    }

    /** The tier of the previous answer, or null if there is none or it was invalid. */
    public Tier getPreviousTier() {
        AnswerResult last = getLastAnswer();
        return last == null ? null : last.tier();
    }

    /** How long ago the current question was sent, on the server clock. */
    public Duration timeSinceQuestionSent() {
        return Duration.between(questionSentAt, clock.instant());
    }

    /** The scoring stack for this game's mode, made once when the game is built. */
    public ScoreRule getScoreRule() {
        return scoreRule;
    }

    public GameStatus getStatus() {
        return state.status();
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public GameMode getMode() {
        return mode;
    }

    public List<AnswerResult> getAnswers() {
        return Collections.unmodifiableList(answers);
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getStreak() {
        return streak;
    }
}
