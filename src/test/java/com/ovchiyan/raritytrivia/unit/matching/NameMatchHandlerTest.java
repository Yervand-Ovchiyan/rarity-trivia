package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.ovchiyan.raritytrivia.matching.AliasMatchHandler;
import com.ovchiyan.raritytrivia.matching.AnswerCheck;
import com.ovchiyan.raritytrivia.matching.NameMatchHandler;
import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;
import com.ovchiyan.raritytrivia.support.ServiceTest;
import com.ovchiyan.raritytrivia.support.TestSeed;

/**
 * The name match link looks up text that is already cleaned, so these tests
 * pass cleaned text straight in. It needs the test seed in the database.
 */
@ServiceTest
@Transactional
class NameMatchHandlerTest {

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AliasRepository aliasRepository;

    private NameMatchHandler handler;

    /** An alias link that counts how often it runs, to see where the chain stops. */
    private CountingAliasMatchHandler aliasLink;

    @BeforeEach
    void createChain() {
        handler = new NameMatchHandler(answerOptionRepository);
        aliasLink = new CountingAliasMatchHandler(aliasRepository);
        handler.then(aliasLink);
    }

    private String matchedName(String questionId, String cleanedText) {
        return handler.handle(AnswerCheck.forQuestion(questionId, cleanedText))
                .matchFound()
                .map(AnswerOption::getName)
                .orElse(null);
    }

    @Test
    void matchesACleanedName() {
        assertThat(matchedName(TestSeed.PLANET, "mars")).isEqualTo("Mars");
    }

    @Test
    void matchesAnAccentedNameStoredInItsCleanedForm() {
        assertThat(matchedName(TestSeed.AFRICA, "cote d ivoire")).isEqualTo("Côte d'Ivoire");
    }

    @Test
    void aNameMatchStopsTheChainBeforeTheAliasLinkRuns() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "united states")).isEqualTo("United States");
        assertThat(aliasLink.calls).isZero();
    }

    @Test
    void withNoNameMatchTheAliasLinkRunsAndFindsTheAlias() {
        assertThat(matchedName(TestSeed.NORTH_AMERICA, "usa")).isEqualTo("United States");
        assertThat(aliasLink.calls).isEqualTo(1);
    }

    @Test
    void findsNoMatchForAnAnswerToADifferentQuestion() {
        assertThat(matchedName(TestSeed.PLANET, "nigeria")).isNull();
    }

    private static class CountingAliasMatchHandler extends AliasMatchHandler {

        private int calls;

        CountingAliasMatchHandler(AliasRepository aliasRepository) {
            super(aliasRepository);
        }

        @Override
        protected AnswerCheck process(AnswerCheck check) {
            calls++;
            return super.process(check);
        }
    }
}
