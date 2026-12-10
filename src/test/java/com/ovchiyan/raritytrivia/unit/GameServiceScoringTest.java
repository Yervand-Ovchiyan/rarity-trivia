package com.ovchiyan.raritytrivia.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.Bonus;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.support.TestSeed;

/** Points and bonuses for each mode. The test clock stands still unless a test moves it. */
class GameServiceScoringTest extends GameServiceTestBase {

    @Test
    void classicModeScoresBasePointsOnly() {
        String gameId = startTestGame(GameMode.CLASSIC);
        answerWithTier(gameId, "RARE");

        AnswerResult result = answerWithTier(gameId, "LEGENDARY");

        assertThat(result.bonuses()).isEmpty();
        assertThat(result.points()).isEqualTo(100);
    }

    @Test
    void streakBonusAppliesOnTheSecondRareOrLegendaryInARow() {
        String gameId = startTestGame(GameMode.STREAK);
        answerWithTier(gameId, "RARE");

        AnswerResult result = answerWithTier(gameId, "RARE");

        assertThat(result.bonuses()).containsExactly(new Bonus("STREAK", 25));
        assertThat(result.points()).isEqualTo(75);
    }

    @Test
    void streakBonusNeverAppliesToTheFirstAnswer() {
        String gameId = startTestGame(GameMode.STREAK);

        AnswerResult result = answerWithTier(gameId, "LEGENDARY");

        assertThat(result.bonuses()).isEmpty();
        assertThat(result.points()).isEqualTo(100);
    }

    @Test
    void anUncommonAnswerBreaksTheStreak() {
        String gameId = startTestGame(GameMode.STREAK);
        answerWithTier(gameId, "RARE");
        answerWithTier(gameId, "UNCOMMON");

        AnswerResult result = answerWithTier(gameId, "RARE");

        assertThat(result.bonuses()).isEmpty();
    }

    @Test
    void anInvalidAnswerBreaksTheStreak() {
        String gameId = startTestGame(GameMode.STREAK);
        answerWithTier(gameId, "LEGENDARY");
        answer(gameId, TestSeed.INVALID_ANSWER);

        AnswerResult result = answerWithTier(gameId, "LEGENDARY");

        assertThat(result.bonuses()).isEmpty();
        assertThat(game(gameId).getStreak()).isEqualTo(1);
    }

    @Test
    void theSessionStreakCountsRareAndLegendaryAnswersInARow() {
        String gameId = startTestGame(GameMode.CLASSIC);
        answerWithTier(gameId, "RARE");
        answerWithTier(gameId, "LEGENDARY");
        assertThat(game(gameId).getStreak()).isEqualTo(2);

        answerWithTier(gameId, "COMMON");
        assertThat(game(gameId).getStreak()).isZero();
    }

    @Test
    void speedBonusAppliesAtNineSeconds() {
        String gameId = startTestGame(GameMode.SPEED);
        clock.advance(Duration.ofSeconds(9));

        AnswerResult result = answerWithTier(gameId, "COMMON");

        assertThat(result.bonuses()).containsExactly(new Bonus("SPEED", 20));
        assertThat(result.points()).isEqualTo(30);
    }

    @Test
    void speedBonusStillAppliesAtExactlyTenSeconds() {
        String gameId = startTestGame(GameMode.SPEED);
        clock.advance(Duration.ofSeconds(10));

        assertThat(answerWithTier(gameId, "COMMON").points()).isEqualTo(30);
    }

    @Test
    void speedBonusDoesNotApplyAtElevenSeconds() {
        String gameId = startTestGame(GameMode.SPEED);
        clock.advance(Duration.ofSeconds(11));

        AnswerResult result = answerWithTier(gameId, "COMMON");

        assertThat(result.bonuses()).isEmpty();
        assertThat(result.points()).isEqualTo(10);
    }

    @Test
    void speedTimerRestartsWhenTheNextQuestionIsSent() {
        String gameId = startTestGame(GameMode.SPEED);
        clock.advance(Duration.ofSeconds(8));
        answerWithTier(gameId, "COMMON");
        clock.advance(Duration.ofSeconds(8));

        // 16 seconds since the start, but only 8 since question 2 was sent.
        assertThat(answerWithTier(gameId, "COMMON").bonuses()).containsExactly(new Bonus("SPEED", 20));
    }

    @Test
    void comboAddsTheStreakBonusThenTheSpeedBonusFor170Points() {
        String gameId = startTestGame(GameMode.COMBO);
        answerWithTier(gameId, "RARE");

        AnswerResult result = answerWithTier(gameId, "LEGENDARY");

        assertThat(result.bonuses()).containsExactly(new Bonus("STREAK", 50), new Bonus("SPEED", 20));
        assertThat(result.points()).isEqualTo(170);
    }

    @Test
    void theTotalScoreAddsUpEveryAnswer() {
        String gameId = startTestGame(GameMode.COMBO);
        answerWithTier(gameId, "RARE");
        AnswerResult second = answerWithTier(gameId, "LEGENDARY");

        // 70 + 170
        assertThat(second.totalScore()).isEqualTo(240);
        assertThat(game(gameId).getTotalScore()).isEqualTo(240);
    }
}
