package com.ovchiyan.raritytrivia.matching;

/**
 * Pattern: Chain of Responsibility (handler).
 * One link in the answer chain. It does its own step, then passes the result to the next link.
 * Why: each cleanup step has one job, and steps can be added or reordered without touching the others.
 */
public abstract class AnswerHandler {

    private AnswerHandler next;

    /** Links the next step and returns it, so a chain reads first.then(second).then(third). */
    public AnswerHandler then(AnswerHandler nextHandler) {
        this.next = nextHandler;
        return nextHandler;
    }

    /** Runs this step and every step after it. */
    public final AnswerCheck handle(AnswerCheck check) {
        AnswerCheck result = process(check);
        return next == null ? result : next.handle(result);
    }

    protected abstract AnswerCheck process(AnswerCheck check);
}
