package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.matching.AnswerCheck;
import com.ovchiyan.raritytrivia.matching.LowercaseHandler;

class LowercaseHandlerTest {

    private final LowercaseHandler handler = new LowercaseHandler();

    @Test
    void lowercasesEveryLetter() {
        assertThat(handler.handle(AnswerCheck.forText("USA")).text()).isEqualTo("usa");
    }

    @Test
    void lowercasesAccentedLettersAndKeepsTheAccent() {
        assertThat(handler.handle(AnswerCheck.forText("CÔTE")).text()).isEqualTo("côte");
    }

    @Test
    void leavesSpacesAlone() {
        assertThat(handler.handle(AnswerCheck.forText(" New  York ")).text()).isEqualTo(" new  york ");
    }
}
