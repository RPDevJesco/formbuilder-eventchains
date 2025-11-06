package com.rpdev.formbuilder.events;

import com.rpdev.formbuilder.eventchains.ChainableEvent;
import com.rpdev.formbuilder.eventchains.EventResult;
import com.rpdev.formbuilder.model.FormBuilderContext;
import com.rpdev.formbuilder.model.UserIntent;
import lombok.extern.slf4j.Slf4j;

/**
 * ValidateIntentEvent - Validates user intent before processing.
 */
@Slf4j
public class ValidateIntentEvent implements ChainableEvent<FormBuilderContext> {
    
    @Override
    public EventResult execute(FormBuilderContext context) {
        UserIntent intent = context.getUserIntent();
        
        if (intent == null) {
            return EventResult.fail("No user intent provided", "MISSING_INTENT");
        }
        
        String action = intent.getAction();
        if (action == null || action.isEmpty()) {
            return EventResult.fail("Intent action is required", "INVALID_ACTION");
        }
        
        switch (action) {
            case "add_field":
                if (intent.getFieldType() == null || intent.getFieldType().isEmpty()) {
                    return EventResult.fail("Field type is required for add_field action", "MISSING_FIELD_TYPE");
                }
                if (!isValidFieldType(intent.getFieldType())) {
                    return EventResult.fail("Invalid field type: " + intent.getFieldType(), "INVALID_FIELD_TYPE");
                }
                break;
                
            case "remove_field":
            case "edit_field":
                if (intent.getFieldId() == null || intent.getFieldId().isEmpty()) {
                    return EventResult.fail("Field ID is required for " + action + " action", "MISSING_FIELD_ID");
                }
                break;
                
            case "move_field":
                if (intent.getFieldId() == null || intent.getFieldId().isEmpty()) {
                    return EventResult.fail("Field ID is required for move_field action", "MISSING_FIELD_ID");
                }
                if (intent.getNewPosition() == null) {
                    return EventResult.fail("New position is required for move_field action", "MISSING_POSITION");
                }
                break;
                
            default:
                return EventResult.fail("Unknown action: " + action, "UNKNOWN_ACTION");
        }
        
        log.info("Intent validated: {}", action);
        return EventResult.ok("Intent validated successfully");
    }
    
    private boolean isValidFieldType(String fieldType) {
        return "text".equals(fieldType) || "number".equals(fieldType) || "select".equals(fieldType);
    }
}
