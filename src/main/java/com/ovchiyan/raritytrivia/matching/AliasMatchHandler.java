package com.ovchiyan.raritytrivia.matching;

import com.ovchiyan.raritytrivia.persistence.Alias;
import com.ovchiyan.raritytrivia.persistence.AliasRepository;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 4b: looks up the cleaned text in the cleaned aliases of the question's valid answers.
 * Why: one job per link. It only runs when no name matched, as the last link in the chain.
 */
public class AliasMatchHandler extends AnswerHandler {

    private final AliasRepository aliasRepository;

    public AliasMatchHandler(AliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        return aliasRepository.findByAnswerOptionQuestionIdAndCleanedText(check.questionId(), check.text())
                .map(Alias::getAnswerOption)
                .map(check::withMatch)
                .orElse(check);
    }
}
