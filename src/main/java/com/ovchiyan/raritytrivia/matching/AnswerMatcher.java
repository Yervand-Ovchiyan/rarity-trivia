package com.ovchiyan.raritytrivia.matching;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ovchiyan.raritytrivia.persistence.AliasRepository;
import com.ovchiyan.raritytrivia.persistence.AnswerOption;
import com.ovchiyan.raritytrivia.persistence.AnswerOptionRepository;

/**
 * Pattern: Chain of Responsibility (client).
 * Builds the two chains, cleanup only and cleanup plus name and alias match, and runs text through them.
 * Why: the link order lives in one place, so GameService and SeedLoader only ask for a result.
 */
@Component
public class AnswerMatcher {

    private final AnswerHandler cleanupChain;
    private final AnswerHandler matchChain;

    public AnswerMatcher(AnswerOptionRepository answerOptionRepository, AliasRepository aliasRepository) {
        this.cleanupChain = new TrimSpacesHandler();
        cleanupChain.then(new LowercaseHandler())
                .then(new AccentsAndPunctuationHandler());

        this.matchChain = new TrimSpacesHandler();
        matchChain.then(new LowercaseHandler())
                .then(new AccentsAndPunctuationHandler())
                .then(new NameMatchHandler(answerOptionRepository))
                .then(new AliasMatchHandler(aliasRepository));
    }

    /** Runs the cleanup links only. The seed loader uses this for stored names and aliases. */
    public String clean(String text) {
        return cleanupChain.handle(AnswerCheck.forText(text)).text();
    }

    /** Runs the whole chain and returns the valid answer the typed text matches, if any. */
    public Optional<AnswerOption> match(String questionId, String typed) {
        return matchChain.handle(AnswerCheck.forQuestion(questionId, typed)).matchFound();
    }
}
