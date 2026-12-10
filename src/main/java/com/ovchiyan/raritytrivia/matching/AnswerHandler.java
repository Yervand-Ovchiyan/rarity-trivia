package com.ovchiyan.raritytrivia.matching;

/**
 * Pattern: Chain of Responsibility (handler).
 * One link in the answer chain. A link either handles the request and stops the chain, or passes it on.
 * Why: each step has one job, and steps can be added or reordered without touching the others.
 */
public abstract class AnswerHandler {

    private AnswerHandler next;

    /** Links the next step and returns it, so a chain reads first.then(second).then(third). */
    public AnswerHandler then(AnswerHandler nextHandler) {
        this.next = nextHandler;
        return nextHandler;
    }

    /** Runs this step, then passes the result on unless it is finished or this is the last link. */
    public final AnswerCheck handle(AnswerCheck check) {
        AnswerCheck result = process(check);
        if (result.isFinished() || next == null) {
            return result;
        }
        return next.handle(result);
    }

    protected abstract AnswerCheck process(AnswerCheck check);
}
