package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.matching.AnswerMatcher;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.support.ServiceTest;
import com.ovchiyan.raritytrivia.support.TestSeed;

/**
 * The two chains the matcher builds: cleanup only, and cleanup plus match.
 * Each test runs in a transaction, like submitAnswer does, so an alias can load its answer.
 */
@ServiceTest
@Transactional
class AnswerMatcherTest {

    @Autowired
    private AnswerMatcher answerMatcher;

    private String matchedName(String questionId, String typed) {
        return answerMatcher.match(questionId, typed).map(AnswerOption::getName).orElse(null);
    }

    @Test
    void cleanRunsTheThreeCleanupStepsInOrder() {
        assertThat(answerMatcher.clean("  São   Tomé & PRÍNCIPE ")).isEqualTo("sao tome principe");
    }

    @Test
    void cleanGivesTheSameTextForANameAndAMessyTypedVersionOfIt() {
        assertThat(answerMatcher.clean("  CÔTE   D’IVOIRE ")).isEqualTo(answerMatcher.clean("Côte d'Ivoire"));
    }

    @Test
    void matchFindsAnAliasTypedWithCapitalsAndSpaces() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "  USA ")).isEqualTo("United States");
    }

    @Test
    void matchFindsAnAccentedNameTypedWithoutAccents() {
        assertThat(matchedName(TestSeed.AFRICA, "Sao Tome and Principe")).isEqualTo("São Tomé and Príncipe");
    }

    @Test
    void matchFindsANameTypedWithCapitals() {
        assertThat(matchedName(TestSeed.PLANET, "MARS")).isEqualTo("Mars");
    }

    @Test
    void matchFindsNothingForTextThatIsEmptyAfterCleanup() {
        assertThat(answerMatcher.match(TestSeed.AFRICA, "?!")).isEmpty();
    }

    @Test
    void cleanGivesEmptyTextForPunctuationOnly() {
        assertThat(answerMatcher.clean(" ?! ")).isEmpty();
    }

    @Test
    void matchFindsNothingForAWrongAnswer() {
        assertThat(answerMatcher.match(TestSeed.AFRICA, "France")).isEmpty();
    }
}
