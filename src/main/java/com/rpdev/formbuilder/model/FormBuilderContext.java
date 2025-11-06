package com.rpdev.formbuilder.model;

import com.rpdev.formbuilder.eventchains.EventContext;

/**
 * FormBuilderContext - Specialized EventContext for Form Builder operations.
 * Extends EventContext with form-specific helper methods.
 */
public class FormBuilderContext extends EventContext {
    
    public FormSchema getFormSchema() {
        return get("form_schema", FormSchema.class).orElse(null);
    }
    
    public void setFormSchema(FormSchema schema) {
        set("form_schema", schema);
    }
    
    public UserIntent getUserIntent() {
        return get("user_intent", UserIntent.class).orElse(null);
    }
    
    public void setUserIntent(UserIntent intent) {
        set("user_intent", intent);
    }
    
    public String getError() {
        return get("error", String.class).orElse(null);
    }
    
    public void setError(String error) {
        set("error", error);
    }
}
