package com.ovchiyan.raritytrivia.rarity;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

/**
 * Pattern: Strategy (concrete strategy).
 * Rarity is the answer's share of all answers to the question: count ÷ total × 100.
 * Why: the formula sits in one class, and GameService only sees the RarityStrategy interface.
 */
@Component
public class ShareOfAnswersRarity implements RarityStrategy {

    @Override
    public double percent(long answerCount, long totalCount) {
        if (totalCount == 0) {
            return 0.0;
        }
        // BigDecimal divides and rounds HALF_UP in one exact step, with no floating point error.
        return BigDecimal.valueOf(answerCount * 100L)
                .divide(BigDecimal.valueOf(totalCount), 1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
