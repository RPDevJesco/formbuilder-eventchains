package com.rpdev.formbuilder.service;

import com.rpdev.formbuilder.eventchains.EventChain;
import com.rpdev.formbuilder.events.ApplyIntentEvent;
import com.rpdev.formbuilder.events.ValidateIntentEvent;
import com.rpdev.formbuilder.middleware.AuditMiddleware;
import com.rpdev.formbuilder.middleware.TimingMiddleware;
import com.rpdev.formbuilder.middleware.ValidationMiddleware;
import com.rpdev.formbuilder.model.FormBuilderContext;
import com.rpdev.formbuilder.model.FormSchema;
import com.rpdev.formbuilder.model.UserIntent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FormBuilderService - Core service for managing form schemas and processing user intents.
 * Uses EventChains pattern for all transformations.
 */
@Slf4j
@Service
public class FormBuilderService {
    
    private final Map<String, FormSchema> formSchemas = new ConcurrentHashMap<>();
    
    private final EventChain<FormBuilderContext> intentChain;
    
    public FormBuilderService() {
        this.intentChain = EventChain.<FormBuilderContext>strict()
                .useMiddleware(new AuditMiddleware<>())
                .useMiddleware(new TimingMiddleware<>())
                .useMiddleware(new ValidationMiddleware<>())
                .addEvent(new ValidateIntentEvent())
                .addEvent(new ApplyIntentEvent());
        
        log.info("FormBuilderService initialized with EventChains pipeline");
    }
    
    /**
     * Create a new form schema.
     */
    public FormSchema createForm(String formId) {
        FormSchema schema = new FormSchema();
        schema.setTitle("New Form");
        formSchemas.put(formId, schema);
        log.info("Created new form: {}", formId);
        return schema;
    }
    
    /**
     * Get a form schema by ID.
     */
    public FormSchema getForm(String formId) {
        return formSchemas.get(formId);
    }
    
    /**
     * Process a user intent through the EventChains pipeline.
     */
    public FormSchema processIntent(String formId, UserIntent intent) {
        FormSchema schema = formSchemas.get(formId);
        if (schema == null) {
            schema = createForm(formId);
        }
        
        FormBuilderContext context = new FormBuilderContext();
        context.setFormSchema(schema);
        context.setUserIntent(intent);
        
        EventChain.ChainResult result = intentChain.execute(context);
        
        if (!result.isSuccess()) {
            log.error("Intent processing failed: {}", result.getFailures());
            throw new RuntimeException("Failed to process intent: " + 
                result.getFailures().get(0).getErrorMessage());
        }
        
        FormSchema updatedSchema = context.getFormSchema();
        formSchemas.put(formId, updatedSchema);
        
        log.info("Intent processed successfully for form: {}", formId);
        return updatedSchema;
    }
    
    /**
     * Update form schema directly (JSON → UI sync).
     */
    public FormSchema updateFormSchema(String formId, FormSchema newSchema) {
        formSchemas.put(formId, newSchema);
        log.info("Form schema updated directly: {}", formId);
        return newSchema;
    }
    
    /**
     * Delete a form.
     */
    public void deleteForm(String formId) {
        formSchemas.remove(formId);
        log.info("Form deleted: {}", formId);
    }
    
    /**
     * Get all form IDs.
     */
    public Iterable<String> getAllFormIds() {
        return formSchemas.keySet();
    }
}
