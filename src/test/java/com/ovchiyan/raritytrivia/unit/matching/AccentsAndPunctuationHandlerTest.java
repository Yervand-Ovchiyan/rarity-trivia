package com.ovchiyan.raritytrivia.unit.matching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ovchiyan.raritytrivia.matching.AccentsAndPunctuationHandler;
import com.ovchiyan.raritytrivia.matching.AnswerCheck;

class AccentsAndPunctuationHandlerTest {

    private final AccentsAndPunctuationHandler handler = new AccentsAndPunctuationHandler();

    private String run(String text) {
        return handler.handle(AnswerCheck.forText(text)).text();
    }

    @Test
    void removesAccentMarks() {
        assertThat(run("são tomé and príncipe")).isEqualTo("sao tome and principe");
    }

    @Test
    void replacesPunctuationWithASpace() {
        assertThat(run("côte d'ivoire")).isEqualTo("cote d ivoire");
    }

    @Test
    void treatsACurlyApostropheLikeAStraightOne() {
        assertThat(run("côte d’ivoire")).isEqualTo(run("côte d'ivoire"));
    }

    @Test
    void collapsesTheSpacesLeftByRemovedPunctuation() {
        assertThat(run("st. kitts & nevis!")).isEqualTo("st kitts nevis");
    }

    @Test
    void keepsLettersAndDigits() {
        assertThat(run("route 66")).isEqualTo("route 66");
    }
}
