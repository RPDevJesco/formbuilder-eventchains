package com.rpdev.formbuilder.events;

import com.rpdev.formbuilder.eventchains.ChainableEvent;
import com.rpdev.formbuilder.eventchains.EventResult;
import com.rpdev.formbuilder.model.FormBuilderContext;
import com.rpdev.formbuilder.model.FormSchema;
import com.rpdev.formbuilder.model.UserIntent;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

/**
 * ApplyIntentEvent - Applies the validated user intent to the form schema.
 */
@Slf4j
public class ApplyIntentEvent implements ChainableEvent<FormBuilderContext> {
    
    @Override
    public EventResult execute(FormBuilderContext context) {
        UserIntent intent = context.getUserIntent();
        FormSchema schema = context.getFormSchema();
        
        if (schema == null) {
            schema = new FormSchema();
            context.setFormSchema(schema);
        }
        
        String action = intent.getAction();
        
        try {
            switch (action) {
                case "add_field":
                    addField(schema, intent);
                    break;
                    
                case "remove_field":
                    removeField(schema, intent);
                    break;
                    
                case "edit_field":
                    editField(schema, intent);
                    break;
                    
                case "move_field":
                    moveField(schema, intent);
                    break;
                    
                default:
                    return EventResult.fail("Unknown action: " + action, "UNKNOWN_ACTION");
            }
            
            schema.setVersion(schema.getVersion() + 1);
            
            log.info("Intent applied: {} - New version: {}", action, schema.getVersion());
            return EventResult.ok("Intent applied successfully");
            
        } catch (Exception e) {
            log.error("Failed to apply intent: {}", e.getMessage());
            return EventResult.fail("Failed to apply intent: " + e.getMessage(), "APPLY_FAILED");
        }
    }
    
    private void addField(FormSchema schema, UserIntent intent) {
        FormSchema.Field field = new FormSchema.Field();
        field.setId(UUID.randomUUID().toString());
        field.setType(intent.getFieldType());
        field.setLabel(intent.getLabel() != null ? intent.getLabel() : "New " + intent.getFieldType() + " field");
        field.setRequired(intent.getRequired() != null ? intent.getRequired() : false);
        field.setPlaceholder(intent.getPlaceholder() != null ? intent.getPlaceholder() : "");
        field.setOrder(schema.getFields().size());
        
        if ("select".equals(intent.getFieldType()) && intent.getOptions() != null) {
            field.setOptions(intent.getOptions());
        }
        
        schema.getFields().add(field);
    }
    
    private void removeField(FormSchema schema, UserIntent intent) {
        schema.getFields().removeIf(field -> field.getId().equals(intent.getFieldId()));
        reorderFields(schema);
    }
    
    private void editField(FormSchema schema, UserIntent intent) {
        FormSchema.Field field = findField(schema, intent.getFieldId());
        if (field == null) {
            throw new IllegalArgumentException("Field not found: " + intent.getFieldId());
        }
        
        if (intent.getLabel() != null) {
            field.setLabel(intent.getLabel());
        }
        if (intent.getRequired() != null) {
            field.setRequired(intent.getRequired());
        }
        if (intent.getPlaceholder() != null) {
            field.setPlaceholder(intent.getPlaceholder());
        }
        if (intent.getOptions() != null && "select".equals(field.getType())) {
            field.setOptions(intent.getOptions());
        }
    }
    
    private void moveField(FormSchema schema, UserIntent intent) {
        FormSchema.Field field = findField(schema, intent.getFieldId());
        if (field == null) {
            throw new IllegalArgumentException("Field not found: " + intent.getFieldId());
        }
        
        schema.getFields().remove(field);
        int newPosition = Math.min(intent.getNewPosition(), schema.getFields().size());
        schema.getFields().add(newPosition, field);
        reorderFields(schema);
    }
    
    private FormSchema.Field findField(FormSchema schema, String fieldId) {
        return schema.getFields().stream()
                .filter(f -> f.getId().equals(fieldId))
                .findFirst()
                .orElse(null);
    }
    
    private void reorderFields(FormSchema schema) {
        for (int i = 0; i < schema.getFields().size(); i++) {
            schema.getFields().get(i).setOrder(i);
        }
    }
}
