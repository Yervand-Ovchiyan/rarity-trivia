package com.ovchiyan.raritytrivia.unit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.support.TestSeed;

/** Answer cleanup and matching, tested through submitAnswer. */
class GameServiceMatchingTest extends GameServiceTestBase {

    @Test
    void anAliasMatchesItsAnswer() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.NORTH_AMERICA);

        AnswerResult result = answer(gameId, "usa");

        assertThat(result.valid()).isTrue();
        assertThat(result.matchedAnswer()).isEqualTo("United States");
    }

    @Test
    void matchingIgnoresCaseExtraSpacesAccentsAndPunctuation() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.AFRICA);

        AnswerResult result = answer(gameId, "  CÔTE   D’IVOIRE ");

        assertThat(result.valid()).isTrue();
        assertThat(result.matchedAnswer()).isEqualTo("Côte d'Ivoire");
    }

    @Test
    void anAccentedNameMatchesWhenTypedWithoutAccents() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.AFRICA);

        AnswerResult result = answer(gameId, "Sao Tome and Principe");

        assertThat(result.matchedAnswer()).isEqualTo("São Tomé and Príncipe");
    }

    @Test
    void theTypedTextIsKeptAsTheyTypedIt() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.PLANET);

        AnswerResult result = answer(gameId, " MARS ");

        assertThat(result.typed()).isEqualTo(" MARS ");
        assertThat(result.matchedAnswer()).isEqualTo("Mars");
    }

    @Test
    void anAnswerWithNoMatchIsInvalidWithZeroPointsAndNoTier() {
        String gameId = startTestGame(GameMode.COMBO);

        AnswerResult result = answer(gameId, TestSeed.INVALID_ANSWER);

        assertThat(result.valid()).isFalse();
        assertThat(result.matchedAnswer()).isNull();
        assertThat(result.rarityPercent()).isNull();
        assertThat(result.tier()).isNull();
        assertThat(result.basePoints()).isZero();
        assertThat(result.bonuses()).isEmpty();
        assertThat(result.points()).isZero();
    }

    @Test
    void anAnswerToADifferentQuestionDoesNotMatch() {
        String gameId = startTestGame(GameMode.CLASSIC);
        skipTo(gameId, TestSeed.PLANET);

        assertThat(answer(gameId, "Nigeria").valid()).isFalse();
    }
}
