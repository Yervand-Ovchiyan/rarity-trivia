package com.ovchiyan.raritytrivia.matching;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 1: trims spaces at both ends and collapses repeated inner spaces to one.
 * Why: one job per link, so "  new   york " and "new york" reach the next link the same.
 */
public class TrimSpacesHandler extends AnswerHandler {

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        return check.withText(check.text().trim().replaceAll("\\s+", " "));
    }
}
