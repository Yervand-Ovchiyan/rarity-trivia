package com.ovchiyan.raritytrivia.game;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.events.AnswerPublisher;
import com.ovchiyan.raritytrivia.events.AnswerSubmittedEvent;
import com.ovchiyan.raritytrivia.matching.AnswerMatcher;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.persistence.QuestionRepository;
import com.ovchiyan.raritytrivia.rarity.RarityStrategy;
import com.ovchiyan.raritytrivia.rarity.TierScore;
import com.ovchiyan.raritytrivia.rarity.TierStrategy;
import com.ovchiyan.raritytrivia.scoring.Score;
import com.ovchiyan.raritytrivia.scoring.ScoreInput;
import com.ovchiyan.raritytrivia.scoring.ScoringFactory;

/**
 * Pattern: Facade (facade).
 * The one entry point for the game. It calls the session, the matching chain, rarity, scoring, and the listeners.
 * Why: the controller calls five short methods and never sees the classes behind them.
 */
@Service
public class GameService {

    public static final String MIXED = "Mixed";

    private static final int QUESTIONS_PER_GAME = 5;

    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final AnswerMatcher answerMatcher;
    private final RarityStrategy rarityStrategy;
    private final TierStrategy tierStrategy;
    private final ScoringFactory scoringFactory;
    private final AnswerPublisher answerPublisher;
    private final Clock clock;
    private final Random random;

    /** Games in memory, keyed by game id. They are gone when the app restarts. */
    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();

    public GameService(QuestionRepository questionRepository, AnswerOptionRepository answerOptionRepository,
            AnswerMatcher answerMatcher, RarityStrategy rarityStrategy, TierStrategy tierStrategy,
            ScoringFactory scoringFactory, AnswerPublisher answerPublisher, Clock clock, Random random) {
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.answerMatcher = answerMatcher;
        this.rarityStrategy = rarityStrategy;
        this.tierStrategy = tierStrategy;
        this.scoringFactory = scoringFactory;
        this.answerPublisher = answerPublisher;
        this.clock = clock;
        this.random = random;
    }

    /** The categories in the database, plus Mixed at the end. */
    public List<String> getCategories() {
        List<String> categories = new ArrayList<>(questionRepository.findCategories());
        categories.add(MIXED);
        return categories;
    }

    /** Creates a game in NOT_STARTED with 5 random questions and the scoring stack for its mode. */
    public GameSession createGame(String category, GameMode mode) {
        GameSession session = new GameSessionBuilder()
                .category(category)
                .mode(mode)
                .questionCount(QUESTIONS_PER_GAME)
                .questions(pickQuestions(category))
                .scoreRule(scoringFactory.forMode(mode))
                .clock(clock)
                .build();
        sessions.put(session.getId(), session);
        return session;
    }

    /** Starts the game if its state allows it, and sends question 1. */
    public GameSession startGame(String gameId) {
        GameSession session = getGame(gameId);
        session.start();
        return session;
    }

    /** Scores one answer to the current question if the game's state allows it, then moves the game on. */
    @Transactional
    public AnswerResult submitAnswer(String gameId, String typed) {
        GameSession session = getGame(gameId);
        return session.answer(() -> scoreAnswer(session, typed));
    }

    /** Finds a game by id, or throws GameNotFoundException. */
    public GameSession getGame(String gameId) {
        GameSession session = sessions.get(gameId);
        if (session == null) {
            throw new GameNotFoundException(gameId);
        }
        return session;
    }

    private List<Question> pickQuestions(String category) {
        List<Question> pool = MIXED.equals(category)
                ? questionRepository.findAllByOrderByIdAsc()
                : questionRepository.findByCategoryOrderByIdAsc(category);
        if (pool.isEmpty()) {
            throw new UnknownCategoryException(category);
        }
        List<Question> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, Math.min(QUESTIONS_PER_GAME, shuffled.size()));
    }

    /** Match, rarity, tier, and score for one answer. Then the listeners update the count, total, and streak. */
    private AnswerResult scoreAnswer(GameSession session, String typed) {
        Duration elapsed = session.timeSinceQuestionSent();
        Question question = session.getCurrentQuestion();
        AnswerOption match = answerMatcher.match(question.getId(), typed).orElse(null);
        Double rarityPercent = match == null ? null : rarityPercent(question, match);
        TierScore tierScore = rarityPercent == null ? null : tierStrategy.tierFor(rarityPercent);
        Tier tier = tierScore == null ? null : tierScore.tier();
        Score score = session.getScoreRule().score(new ScoreInput(tierScore, session.getPreviousTier(), elapsed));

        answerPublisher.publish(new AnswerSubmittedEvent(session, match, tier, score.points()));

        return new AnswerResult(question.getId(), question.getText(), typed, match != null,
                match == null ? null : match.getName(), rarityPercent, tier, score.basePoints(), score.bonuses(),
                score.points(), session.getTotalScore());
    }

    /** Uses the counts from before this answer is added. */
    private double rarityPercent(Question question, AnswerOption match) {
        long total = answerOptionRepository.sumCountsByQuestionId(question.getId());
        return rarityStrategy.percent(match.getAnswerCount(), total);
    }
}
