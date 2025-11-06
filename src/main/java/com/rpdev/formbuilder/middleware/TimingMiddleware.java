package com.rpdev.formbuilder.middleware;

import com.rpdev.formbuilder.eventchains.ChainableEvent;
import com.rpdev.formbuilder.eventchains.EventContext;
import com.rpdev.formbuilder.eventchains.EventResult;
import com.rpdev.formbuilder.eventchains.ExecuteDelegate;
import com.rpdev.formbuilder.eventchains.Middleware;
import lombok.extern.slf4j.Slf4j;

/**
 * TimingMiddleware - Measures and logs execution time for each event.
 */
@Slf4j
public class TimingMiddleware<T extends EventContext> implements Middleware<T> {
    
    @Override
    public ExecuteDelegate<T> apply(ExecuteDelegate<T> next) {
        return (event, context) -> {
            long startTime = System.currentTimeMillis();
            
            EventResult result = next.execute(event, context);
            
            long duration = System.currentTimeMillis() - startTime;
            log.info("Event executed in {}ms - Success: {}", duration, result.isSuccess());
            
            context.set("last_event_duration_ms", duration);
            
            return result;
        };
    }
}
