package com.ovchiyan.raritytrivia.matching;

import java.util.Locale;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 2: lowercases the text.
 * Why: one job per link, so "USA" and "usa" reach the next link the same.
 */
public class LowercaseHandler extends AnswerHandler {

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        // Locale.ROOT keeps the result the same on every computer, whatever its language setting.
        return check.withText(check.text().toLowerCase(Locale.ROOT));
    }
}
