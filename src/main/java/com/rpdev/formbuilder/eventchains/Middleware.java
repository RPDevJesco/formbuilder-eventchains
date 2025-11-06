package com.rpdev.formbuilder.eventchains;

import java.util.function.Function;

/**
 * Middleware - Interface for cross-cutting concerns that wrap event execution.
 * Middleware is executed in LIFO order (last added wraps first).
 */
@FunctionalInterface
public interface Middleware<T extends EventContext> extends Function<ExecuteDelegate<T>, ExecuteDelegate<T>> {
    /**
     * Wrap the next execution delegate with middleware logic.
     * 
     * @param next The next delegate in the pipeline
     * @return A new delegate that wraps the next one
     */
    @Override
    ExecuteDelegate<T> apply(ExecuteDelegate<T> next);
}
