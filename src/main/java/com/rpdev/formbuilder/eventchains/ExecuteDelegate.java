package com.rpdev.formbuilder.eventchains;

/**
 * ExecuteDelegate - Functional interface representing a single step in the execution pipeline.
 * Used for middleware composition.
 */
@FunctionalInterface
public interface ExecuteDelegate<T extends EventContext> {
    /**
     * Execute the next step in the pipeline.
     * 
     * @param event The event to execute
     * @param context The shared event context
     * @return EventResult indicating success or failure
     */
    EventResult execute(ChainableEvent<T> event, T context);
}
