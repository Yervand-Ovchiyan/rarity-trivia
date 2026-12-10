package com.ovchiyan.raritytrivia.game;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.persistence.Alias;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.Question;
import com.ovchiyan.raritytrivia.persistence.QuestionRepository;

/**
 * All the game rules: creating and starting games, cleaning and matching
 * answers, rarity, tiers, points, bonuses, and the updates after each answer.
 */
@Service
public class GameService {

    public static final String MIXED = "Mixed";

    private static final int QUESTIONS_PER_GAME = 5;
    private static final Duration SPEED_LIMIT = Duration.ofSeconds(10);
    private static final int SPEED_BONUS_POINTS = 20;

    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final AliasRepository aliasRepository;
    private final Clock clock;
    private final Random random;

    /** Games in memory, keyed by game id. They are gone when the app restarts. */
    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();

    public GameService(QuestionRepository questionRepository, AnswerOptionRepository answerOptionRepository,
            AliasRepository aliasRepository, Clock clock, Random random) {
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.aliasRepository = aliasRepository;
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

        // Step 1: clean the typed text, then look for a matching name, then a matching alias.
        String cleaned = cleanText(typed);
        AnswerOption match = answerOptionRepository.findByQuestionIdAndCleanedName(question.getId(), cleaned)
                .or(() -> aliasRepository.findByAnswerOptionQuestionIdAndCleanedText(question.getId(), cleaned)
                        .map(Alias::getAnswerOption))
                .orElse(null);

        Double rarityPercent = null;
        Tier tier = null;
        int basePoints = 0;
        int points = 0;
        List<Bonus> bonuses = new ArrayList<>();

        if (match != null) {
            // Step 2: rarity and tier, using the counts from before this answer.
            long total = answerOptionRepository.sumCountsByQuestionId(question.getId());
            rarityPercent = total == 0 ? 0.0 : BigDecimal.valueOf(match.getAnswerCount() * 100L)
                    .divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP)
                    .doubleValue();

            if (rarityPercent >= 15) {
                tier = Tier.COMMON;
            } else if (rarityPercent >= 5) {
                tier = Tier.UNCOMMON;
            } else if (rarityPercent >= 1) {
                tier = Tier.RARE;
            } else {
                tier = Tier.LEGENDARY;
            }

            // Step 3: base points for the tier.
            basePoints = switch (tier) {
                case COMMON -> 10;
                case UNCOMMON -> 25;
                case RARE -> 50;
                case LEGENDARY -> 100;
            };
            points = basePoints;

            // Step 4: bonuses for the mode, in order: streak first, then speed.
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

        // Step 5: the updates after scoring: the count, the total, and the streak.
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

        // Step 6: send the next question, or finish after the last one.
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

    /**
     * Answer cleanup, section 4 steps 1 to 3: trim and collapse spaces, lowercase,
     * remove accent marks, and replace punctuation with spaces.
     * The seed loader uses it too, so stored names and typed answers match.
     */
    public static String cleanText(String text) {
        String result = text.trim().replaceAll("\\s+", " ");
        result = result.toLowerCase(Locale.ROOT);
        result = Normalizer.normalize(result, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        result = result.replaceAll("[^\\p{L}\\p{N} ]", " ");
        return result.trim().replaceAll("\\s+", " ");
    }
}
