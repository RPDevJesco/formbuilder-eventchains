package com.rpdev.formbuilder.eventchains;

/**
 * ChainableEvent - Interface for discrete units of work in the workflow.
 * Each event implements business logic and can read/write to the shared EventContext.
 */
@FunctionalInterface
public interface ChainableEvent<T extends EventContext> {
    /**
     * Execute the event with the given context.
     * 
     * @param context The shared event context
     * @return EventResult indicating success or failure
     */
    EventResult execute(T context);
}
