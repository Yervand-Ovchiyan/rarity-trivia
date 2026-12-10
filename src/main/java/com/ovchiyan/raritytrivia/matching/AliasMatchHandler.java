package com.ovchiyan.raritytrivia.matching;

import com.ovchiyan.raritytrivia.persistence.Alias;
import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;

/**
 * Pattern: Chain of Responsibility (concrete handler).
 * Step 4: looks up the cleaned text in the question's cleaned names, then in its cleaned aliases.
 * Why: one job per link, and it runs last, so it only ever sees fully cleaned text.
 */
public class AliasMatchHandler extends AnswerHandler {

    private final AnswerOptionRepository answerOptionRepository;
    private final AliasRepository aliasRepository;

    public AliasMatchHandler(AnswerOptionRepository answerOptionRepository, AliasRepository aliasRepository) {
        this.answerOptionRepository = answerOptionRepository;
        this.aliasRepository = aliasRepository;
    }

    @Override
    protected AnswerCheck process(AnswerCheck check) {
        return answerOptionRepository.findByQuestionIdAndCleanedName(check.questionId(), check.text())
                .or(() -> aliasRepository.findByAnswerOptionQuestionIdAndCleanedText(check.questionId(), check.text())
                        .map(Alias::getAnswerOption))
                .map(check::withMatch)
                .orElse(check);
    }
}
