package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.matching.AliasMatchHandler;
import com.ovchiyan.raritytrivia.matching.AnswerCheck;
import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.support.ServiceTest;
import com.ovchiyan.raritytrivia.support.TestSeed;

/**
 * The alias match link looks up text that is already cleaned, so these tests
 * pass cleaned text straight in. It needs the test seed in the database.
 * Each test runs in a transaction, like submitAnswer does, so an alias can load its answer.
 */
@ServiceTest
@Transactional
class AliasMatchHandlerTest {

    @Autowired
    private AliasRepository aliasRepository;

    private AliasMatchHandler handler;

    @BeforeEach
    void createHandler() {
        handler = new AliasMatchHandler(aliasRepository);
    }

    private String matchedName(String questionId, String cleanedText) {
        return handler.handle(AnswerCheck.forQuestion(questionId, cleanedText))
                .matchFound()
                .map(AnswerOption::getName)
                .orElse(null);
    }

    @Test
    void matchesACleanedAliasToItsAnswer() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "usa")).isEqualTo("United States");
    }

    @Test
    void matchesAnOldNameStoredAsAnAlias() {
        assertThat(matchedName(TestSeed.AFRICA, "swaziland")).isEqualTo("Eswatini");
    }

    @Test
    void doesNotLookUpNamesBecauseThatIsTheNameLinksJob() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "united states")).isNull();
    }

    @Test
    void findsNoMatchForTextThatIsNotCleaned() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "USA")).isNull();
    }

    @Test
    void findsNoMatchForAnAliasOfADifferentQuestion() {
        assertThat(matchedName(TestSeed.PLANET, "usa")).isNull();
    }

    @Test
    void keepsTheTextWhenItFindsAMatch() {
        AnswerCheck result = handler.handle(AnswerCheck.forQuestion(TestSeed.NORTH_AMERICA, "usa"));

        assertThat(result.text()).isEqualTo("usa");
    }
}
