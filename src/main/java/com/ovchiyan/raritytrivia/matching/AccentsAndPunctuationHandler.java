package com.ovchiyan.raritytrivia.matching;

import java.text.Normalizer;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 3: removes accent marks, replaces punctuation with spaces, and collapses spaces again.
 * Why: one job per link, so "Côte d’Ivoire" and "cote d ivoire" reach the next link the same.
 */
public class AccentsAndPunctuationHandler extends AnswerHandler {

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        // NFD splits "ô" into "o" plus an accent mark, and \p{M} removes the marks.
        String text = Normalizer.normalize(check.text(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        text = text.replaceAll("[^\\p{L}\\p{N} ]", " ");
        return check.withText(text.trim().replaceAll("\\s+", " "));
    }
}
