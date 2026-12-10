package com.ovchiyan.raritytrivia.events;

import java.util.List;

import org.springframework.stereotype.Component;

/**
 * Pattern: Observer (subject).
 * Sends each answer submitted event to every listener, in their @Order.
 * Why: Spring finds the listeners and injects the list, so the publisher never names one.
 */
@Component
public class AnswerPublisher {

    private final List<AnswerListener> listeners;

    public AnswerPublisher(List<AnswerListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    public void publish(AnswerSubmittedEvent event) {
        for (AnswerListener listener : listeners) {
            listener.onAnswerSubmitted(event);
        }
    }

    /** The listeners in the order they run. */
    public List<AnswerListener> getListeners() {
        return listeners;
    }
}
