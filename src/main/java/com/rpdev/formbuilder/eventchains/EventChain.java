package com.rpdev.formbuilder.eventchains;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * EventChain - Orchestrates sequential execution of events through middleware pipeline.
 * Implements the EventChains pattern with composable middleware.
 */
public class EventChain<T extends EventContext> {
    private final List<ChainableEvent<T>> events;
    private final List<Middleware<T>> middlewares;
    @Getter
    private final FaultTolerance faultTolerance;

    public enum FaultTolerance {
        STRICT,   // Any failure stops the chain
        LENIENT   // Continue on non-critical failures
    }

    private EventChain(FaultTolerance faultTolerance) {
        this.events = new ArrayList<>();
        this.middlewares = new ArrayList<>();
        this.faultTolerance = faultTolerance;
    }

    /**
     * Create a new EventChain with STRICT fault tolerance.
     */
    public static <T extends EventContext> EventChain<T> strict() {
        return new EventChain<>(FaultTolerance.STRICT);
    }

    /**
     * Create a new EventChain with LENIENT fault tolerance.
     */
    public static <T extends EventContext> EventChain<T> lenient() {
        return new EventChain<>(FaultTolerance.LENIENT);
    }

    /**
     * Add an event to the chain.
     */
    public EventChain<T> addEvent(ChainableEvent<T> event) {
        this.events.add(event);
        return this;
    }

    /**
     * Add middleware to the chain.
     * Middleware is executed in LIFO order (last added wraps first).
     */
    public EventChain<T> useMiddleware(Middleware<T> middleware) {
        this.middlewares.add(middleware);
        return this;
    }

    /**
     * Execute the entire chain with the given context.
     */
    public ChainResult execute(T context) {
        List<EventFailure> failures = new ArrayList<>();

        ExecuteDelegate<T> pipeline = (event, ctx) -> event.execute(ctx);
        
        for (int i = middlewares.size() - 1; i >= 0; i--) {
            pipeline = middlewares.get(i).apply(pipeline);
        }

        for (int i = 0; i < events.size(); i++) {
            ChainableEvent<T> event = events.get(i);
            
            try {
                EventResult result = pipeline.execute(event, context);
                
                if (!result.isSuccess()) {
                    EventFailure failure = new EventFailure(
                        "Event_" + i,
                        result.getMessage(),
                        result.getErrorCode()
                    );
                    failures.add(failure);
                    
                    if (faultTolerance == FaultTolerance.STRICT) {
                        return new ChainResult(false, failures);
                    }
                }
            } catch (Exception e) {
                EventFailure failure = new EventFailure(
                    "Event_" + i,
                    e.getMessage(),
                    "EXCEPTION"
                );
                failures.add(failure);
                
                if (faultTolerance == FaultTolerance.STRICT) {
                    return new ChainResult(false, failures);
                }
            }
        }

        return new ChainResult(failures.isEmpty(), failures);
    }

    /**
     * EventFailure - Records a single event failure.
     */
    @Getter
    public static class EventFailure {
        private final String eventName;
        private final String errorMessage;
        private final String errorCode;

        public EventFailure(String eventName, String errorMessage, String errorCode) {
            this.eventName = eventName;
            this.errorMessage = errorMessage;
            this.errorCode = errorCode;
        }

        @Override
        public String toString() {
            return "EventFailure{" +
                    "eventName='" + eventName + '\'' +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", errorCode='" + errorCode + '\'' +
                    '}';
        }
    }

    /**
     * ChainResult - Final result of chain execution.
     */
    @Getter
    public static class ChainResult {
        private final boolean success;
        private final List<EventFailure> failures;

        public ChainResult(boolean success, List<EventFailure> failures) {
            this.success = success;
            this.failures = failures;
        }

        @Override
        public String toString() {
            return "ChainResult{" +
                    "success=" + success +
                    ", failures=" + failures +
                    '}';
        }
    }
}
