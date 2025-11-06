package com.rpdev.formbuilder.middleware;

import com.rpdev.formbuilder.eventchains.ChainableEvent;
import com.rpdev.formbuilder.eventchains.EventContext;
import com.rpdev.formbuilder.eventchains.EventResult;
import com.rpdev.formbuilder.eventchains.ExecuteDelegate;
import com.rpdev.formbuilder.eventchains.Middleware;
import lombok.extern.slf4j.Slf4j;

/**
 * ValidationMiddleware - Validates context state before and after event execution.
 */
@Slf4j
public class ValidationMiddleware<T extends EventContext> implements Middleware<T> {
    
    @Override
    public ExecuteDelegate<T> apply(ExecuteDelegate<T> next) {
        return (event, context) -> {
            if (context.has("validation_error")) {
                log.warn("Context has validation error before event execution");
            }
            
            EventResult result = next.execute(event, context);
            
            if (!result.isSuccess()) {
                log.error("Event failed: {}", result.getMessage());
                context.set("validation_error", result.getMessage());
            }
            
            return result;
        };
    }
}
