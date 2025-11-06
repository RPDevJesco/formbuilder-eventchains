package com.rpdev.formbuilder.controller;

import com.rpdev.formbuilder.model.FormSchema;
import com.rpdev.formbuilder.model.UserIntent;
import com.rpdev.formbuilder.service.FormBuilderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * FormBuilderController - REST API for form builder operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FormBuilderController {
    
    private final FormBuilderService formBuilderService;
    
    /**
     * Create a new form.
     */
    @PostMapping
    public ResponseEntity<FormSchema> createForm(@RequestParam String formId) {
        log.info("Creating new form: {}", formId);
        FormSchema schema = formBuilderService.createForm(formId);
        return ResponseEntity.ok(schema);
    }
    
    /**
     * Get a form by ID.
     */
    @GetMapping("/{formId}")
    public ResponseEntity<FormSchema> getForm(@PathVariable String formId) {
        log.info("Getting form: {}", formId);
        FormSchema schema = formBuilderService.getForm(formId);
        if (schema == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(schema);
    }
    
    /**
     * Process a user intent (UI → JSON transformation).
     */
    @PostMapping("/{formId}/intent")
    public ResponseEntity<FormSchema> processIntent(
            @PathVariable String formId,
            @RequestBody UserIntent intent) {
        log.info("Processing intent for form {}: {}", formId, intent.getAction());
        try {
            FormSchema schema = formBuilderService.processIntent(formId, intent);
            return ResponseEntity.ok(schema);
        } catch (Exception e) {
            log.error("Failed to process intent: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Update form schema directly (JSON → UI sync).
     */
    @PutMapping("/{formId}")
    public ResponseEntity<FormSchema> updateForm(
            @PathVariable String formId,
            @RequestBody FormSchema schema) {
        log.info("Updating form schema: {}", formId);
        FormSchema updated = formBuilderService.updateFormSchema(formId, schema);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * Delete a form.
     */
    @DeleteMapping("/{formId}")
    public ResponseEntity<Void> deleteForm(@PathVariable String formId) {
        log.info("Deleting form: {}", formId);
        formBuilderService.deleteForm(formId);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Get all form IDs.
     */
    @GetMapping
    public ResponseEntity<Iterable<String>> getAllForms() {
        log.info("Getting all forms");
        return ResponseEntity.ok(formBuilderService.getAllFormIds());
    }
}
