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
    void emptyTextAfterCleanupStopsTheChainWithNoMatch() {
        CountingHandler last = new CountingHandler();
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(new LowercaseHandler())
                .then(new AccentsAndPunctuationHandler())
                .then(last);

        AnswerCheck result = chain.handle(AnswerCheck.forQuestion("test-planet", " ?!. "));

        assertThat(result.text()).isEmpty();
        assertThat(result.matchFound()).isEmpty();
        assertThat(last.calls).isZero();
    }

    @Test
    void theChainStopsAtTheFirstLinkThatLeavesNoText() {
        CountingHandler second = new CountingHandler();
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(second);

        chain.handle(AnswerCheck.forText("   "));

        assertThat(second.calls).isZero();
    }

    @Test
    void theChainKeepsGoingWhileThereIsTextAndNoMatch() {
        CountingHandler second = new CountingHandler();
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(second);

        chain.handle(AnswerCheck.forText(" mars "));

        assertThat(second.calls).isEqualTo(1);
    }

    @Test
    void aChainWithNoMatchLinkFindsNoMatch() {
        AnswerHandler chain = new TrimSpacesHandler();
        chain.then(new LowercaseHandler());

        assertThat(chain.handle(AnswerCheck.forQuestion("test-planet", "Mars")).matchFound()).isEmpty();
    }

    /** A link that changes nothing and counts how often it runs. */
    private static class CountingHandler extends AnswerHandler {

        private int calls;

        @Override
        protected AnswerCheck process(AnswerCheck check) {
            calls++;
            return check;
        }
    }
}
