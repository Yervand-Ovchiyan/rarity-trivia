package com.ovchiyan.raritytrivia.game;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.matching.AnswerMatcher;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.persistence.QuestionRepository;
import com.ovchiyan.raritytrivia.rarity.RarityStrategy;
import com.ovchiyan.raritytrivia.rarity.TierScore;
import com.ovchiyan.raritytrivia.rarity.TierStrategy;

/**
 * The game rules: creating and starting games, points, bonuses, and the updates
 * after each answer. Answer matching is in the matching package, and rarity and
 * tiers are in the rarity package.
 */
@Service
public class GameService {

    public static final String MIXED = "Mixed";

    private static final int QUESTIONS_PER_GAME = 5;
    private static final Duration SPEED_LIMIT = Duration.ofSeconds(10);
    private static final int SPEED_BONUS_POINTS = 20;

    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final AnswerMatcher answerMatcher;
    private final RarityStrategy rarityStrategy;
    private final TierStrategy tierStrategy;
    private final Clock clock;
    private final Random random;

    /** Games in memory, keyed by game id. They are gone when the app restarts. */
    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();

    public GameService(QuestionRepository questionRepository, AnswerOptionRepository answerOptionRepository,
            AnswerMatcher answerMatcher, RarityStrategy rarityStrategy, TierStrategy tierStrategy, Clock clock,
            Random random) {
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.answerMatcher = answerMatcher;
        this.rarityStrategy = rarityStrategy;
        this.tierStrategy = tierStrategy;
        this.clock = clock;
        this.random = random;
    }

    /** The categories in the database, plus Mixed at the end. */
    public List<String> getCategories() {
        List<String> categories = new ArrayList<>(questionRepository.findCategories());
        categories.add(MIXED);
        return categories;
    }

    /** Creates a game in NOT_STARTED and picks its 5 questions at random. */
    public GameSession createGame(String category, GameMode mode) {
        List<Question> pool;
        if (MIXED.equals(category)) {
            pool = questionRepository.findAllByOrderByIdAsc();
        } else {
            pool = questionRepository.findByCategoryOrderByIdAsc(category);
        }
        if (pool.isEmpty()) {
            throw new UnknownCategoryException(category);
        }

        List<Question> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, random);
        List<Question> picked = shuffled.subList(0, Math.min(QUESTIONS_PER_GAME, shuffled.size()));

        GameSession session = new GameSession(UUID.randomUUID().toString(), category, mode, picked);
        sessions.put(session.getId(), session);
        return session;
    }

    /** Moves a NOT_STARTED game to IN_PROGRESS and sends question 1. */
    public GameSession startGame(String gameId) {
        GameSession session = getGame(gameId);
        if (session.getStatus() == GameStatus.IN_PROGRESS) {
            throw new GameStateException("This game has already started.");
        }
        if (session.getStatus() == GameStatus.FINISHED) {
            throw new GameStateException("This game is finished. Create a new game to play again.");
        }

        session.setStatus(GameStatus.IN_PROGRESS);
        session.setQuestionSentAt(clock.instant());
        return session;
    }

    /** Scores one answer to the current question and moves the game on. */
    @Transactional
    public AnswerResult submitAnswer(String gameId, String typed) {
        GameSession session = getGame(gameId);
        if (session.getStatus() == GameStatus.NOT_STARTED) {
            throw new GameStateException("This game has not started yet. Start it before you answer.");
        }
        if (session.getStatus() == GameStatus.FINISHED) {
            throw new GameStateException("This game is finished. It does not take more answers.");
        }

        Instant answeredAt = clock.instant();
        Question question = session.getCurrentQuestion();

        // Step 1: the matching chain cleans the typed text and looks it up.
        AnswerOption match = answerMatcher.match(question.getId(), typed).orElse(null);

        Double rarityPercent = null;
        Tier tier = null;
        int basePoints = 0;
        int points = 0;
        List<Bonus> bonuses = new ArrayList<>();

        if (match != null) {
            // Step 2: rarity, tier, and base points, using the counts from before this answer.
            long total = answerOptionRepository.sumCountsByQuestionId(question.getId());
            rarityPercent = rarityStrategy.percent(match.getAnswerCount(), total);
            TierScore tierScore = tierStrategy.tierFor(rarityPercent);
            tier = tierScore.tier();
            basePoints = tierScore.basePoints();
            points = basePoints;

            // Step 3: bonuses for the mode, in order: streak first, then speed.
            boolean streakBonusOn = switch (session.getMode()) {
                case STREAK, COMBO -> true;
                case CLASSIC, SPEED -> false;
            };
            boolean speedBonusOn = switch (session.getMode()) {
                case SPEED, COMBO -> true;
                case CLASSIC, STREAK -> false;
            };

            AnswerResult previous = session.getLastAnswer();
            boolean previousWasRare = previous != null
                    && (previous.tier() == Tier.RARE || previous.tier() == Tier.LEGENDARY);
            boolean thisIsRare = tier == Tier.RARE || tier == Tier.LEGENDARY;
            if (streakBonusOn && thisIsRare && previousWasRare) {
                int withStreak = points * 3 / 2;
                bonuses.add(new Bonus("STREAK", withStreak - points));
                points = withStreak;
            }

            Duration elapsed = Duration.between(session.getQuestionSentAt(), answeredAt);
            if (speedBonusOn && elapsed.compareTo(SPEED_LIMIT) <= 0) {
                bonuses.add(new Bonus("SPEED", SPEED_BONUS_POINTS));
                points += SPEED_BONUS_POINTS;
            }
        }

        // Step 4: the updates after scoring: the count, the total, and the streak.
        if (match != null) {
            match.incrementCount();
        }
        session.addPoints(points);
        if (tier == Tier.RARE || tier == Tier.LEGENDARY) {
            session.setStreak(session.getStreak() + 1);
        } else {
            session.setStreak(0);
        }

        AnswerResult result = new AnswerResult(question.getId(), question.getText(), typed, match != null,
                match != null ? match.getName() : null, rarityPercent, tier, basePoints, List.copyOf(bonuses),
                points, session.getTotalScore());
        session.addAnswer(result);

        // Step 5: send the next question, or finish after the last one.
        session.moveToNextQuestion();
        if (session.getCurrentIndex() >= session.getQuestionCount()) {
            session.setStatus(GameStatus.FINISHED);
            session.setQuestionSentAt(null);
        } else {
            session.setQuestionSentAt(answeredAt);
        }
        return result;
    }

    /** Finds a game by id, or throws GameNotFoundException. */
    public GameSession getGame(String gameId) {
        GameSession session = sessions.get(gameId);
        if (session == null) {
            throw new GameNotFoundException(gameId);
        }
        return session;
    }
}
