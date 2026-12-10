package com.ovchiyan.raritytrivia.matching;

import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 4a: looks up the cleaned text in the cleaned names of the question's valid answers.
 * Why: one job per link. A name match handles the request and stops the chain before the alias lookup.
 */
public class NameMatchHandler extends AnswerHandler {

    private final AnswerOptionRepository answerOptionRepository;

    public NameMatchHandler(AnswerOptionRepository answerOptionRepository) {
        this.answerOptionRepository = answerOptionRepository;
    }

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        return answerOptionRepository.findByQuestionIdAndCleanedName(check.questionId(), check.text())
                .map(check::withMatch)
                .orElse(check);
    }
}
