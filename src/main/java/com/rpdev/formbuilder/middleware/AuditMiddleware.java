package com.rpdev.formbuilder.middleware;

import com.rpdev.formbuilder.eventchains.ChainableEvent;
import com.rpdev.formbuilder.eventchains.EventContext;
import com.rpdev.formbuilder.eventchains.EventResult;
import com.rpdev.formbuilder.eventchains.ExecuteDelegate;
import com.rpdev.formbuilder.eventchains.Middleware;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AuditMiddleware - Logs all events and their outcomes for audit trail.
 */
@Slf4j
public class AuditMiddleware<T extends EventContext> implements Middleware<T> {
    
    @Override
    public ExecuteDelegate<T> apply(ExecuteDelegate<T> next) {
        return (event, context) -> {
            if (!context.has("audit_log")) {
                context.set("audit_log", new ArrayList<Map<String, Object>>());
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> auditLog = (List<Map<String, Object>>) context.get("audit_log");
            
            Map<String, Object> entry = new HashMap<>();
            entry.put("timestamp", Instant.now().toString());
            entry.put("event", event.getClass().getSimpleName());
            
            long startTime = System.currentTimeMillis();
            EventResult result = next.execute(event, context);
            long duration = System.currentTimeMillis() - startTime;
            
            entry.put("duration_ms", duration);
            entry.put("success", result.isSuccess());
            if (!result.isSuccess()) {
                entry.put("error", result.getMessage());
            }
            
            auditLog.add(entry);
            
            log.info("Audit: {} - Success: {} - Duration: {}ms", 
                event.getClass().getSimpleName(), result.isSuccess(), duration);
            
            return result;
        };
    }
}
