package com.ovchiyan.raritytrivia.game;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.scoring.ScoreRule;

/**
 * One game in progress. Sessions live in memory only. GameService changes
 * the fields as the game moves from question to question.
 */
public class GameSession {

    private final String id;
    private final String category;
    private final GameMode mode;
    private final List<Question> questions;
    private final ScoreRule scoreRule;
    private final List<AnswerResult> answers = new ArrayList<>();

    private GameStatus status = GameStatus.NOT_STARTED;
    private int currentIndex;
    private Instant questionSentAt;
    private int totalScore;
    private int streak;

    public GameSession(String id, String category, GameMode mode, List<Question> questions, ScoreRule scoreRule) {
        this.id = id;
        this.category = category;
        this.mode = mode;
        this.questions = List.copyOf(questions);
        this.scoreRule = scoreRule;
    }

    /** The question the player has to answer now, or null if the game is not in progress. */
    public Question getCurrentQuestion() {
        return status == GameStatus.IN_PROGRESS ? questions.get(currentIndex) : null;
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

    /** The scoring stack for this game's mode, made once when the game is created. */
    ScoreRule getScoreRule() {
        return scoreRule;
    }

    void addAnswer(AnswerResult answer) {
        answers.add(answer);
    }

    void addPoints(int points) {
        totalScore += points;
    }

    void moveToNextQuestion() {
        currentIndex++;
    }

    void setStatus(GameStatus status) {
        this.status = status;
    }

    void setQuestionSentAt(Instant questionSentAt) {
        this.questionSentAt = questionSentAt;
    }

    void setStreak(int streak) {
        this.streak = streak;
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

    public GameStatus getStatus() {
        return status;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public Instant getQuestionSentAt() {
        return questionSentAt;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getStreak() {
        return streak;
    }
}
