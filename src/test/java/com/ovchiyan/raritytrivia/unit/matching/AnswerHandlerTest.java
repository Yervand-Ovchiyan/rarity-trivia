package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.matching.AccentsAndPunctuationHandler;
import com.ovchiyan.raritytrivia.matching.AnswerCheck;
import com.ovchiyan.raritytrivia.matching.AnswerHandler;
import com.ovchiyan.raritytrivia.matching.LowercaseHandler;
import com.ovchiyan.raritytrivia.matching.TrimSpacesHandler;

/** How links join into a chain. The steps themselves have their own tests. */
class AnswerHandlerTest {

    @Test
    void thenReturnsTheNextLinkSoLinksCanBeJoinedInOneLine() {
        AnswerHandler first = new TrimSpacesHandler();
        LowercaseHandler second = new LowercaseHandler();

        assertThat(first.then(second)).isSameAs(second);
    }

    @Test
    void eachLinkPassesItsResultToTheNextLink() {
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(new LowercaseHandler())
                .then(new AccentsAndPunctuationHandler());

        assertThat(chain.handle(AnswerCheck.forText("  CÔTE   D’IVOIRE ")).text()).isEqualTo("cote d ivoire");
    }

    @Test
    void aLinkWithNoNextLinkReturnsItsOwnResult() {
        AnswerHandler last = new LowercaseHandler();

        assertThat(last.handle(AnswerCheck.forText("MARS")).text()).isEqualTo("mars");
    }

    @Test
    void aChainWithNoMatchLinkFindsNoMatch() {
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(new LowercaseHandler());

        assertThat(chain.handle(AnswerCheck.forQuestion("test-planet", "Mars")).matchFound()).isEmpty();
    }
}
