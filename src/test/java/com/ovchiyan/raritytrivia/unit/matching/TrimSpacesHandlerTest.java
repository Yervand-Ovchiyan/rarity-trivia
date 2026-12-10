package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.matching.AnswerCheck;
import com.ovchiyan.raritytrivia.matching.TrimSpacesHandler;

class TrimSpacesHandlerTest {

    private final TrimSpacesHandler handler = new TrimSpacesHandler();

    @Test
    void trimsSpacesAtBothEnds() {
        assertThat(handler.handle(AnswerCheck.forText("  Mars  ")).text()).isEqualTo("Mars");
    }

    @Test
    void collapsesRepeatedInnerSpacesAndTabsToOneSpace() {
        assertThat(handler.handle(AnswerCheck.forText("New \t  York")).text()).isEqualTo("New York");
    }

    @Test
    void leavesCaseAndPunctuationForTheLaterLinks() {
        assertThat(handler.handle(AnswerCheck.forText(" Côte d'Ivoire ")).text()).isEqualTo("Côte d'Ivoire");
    }

    @Test
    void keepsTheQuestionId() {
        AnswerCheck result = handler.handle(AnswerCheck.forQuestion("test-planet", " mars "));

        assertThat(result.questionId()).isEqualTo("test-planet");
    }
}
