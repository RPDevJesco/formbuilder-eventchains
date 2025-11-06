package com.rpdev.formbuilder.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * FormSchema - Represents the complete form definition.
 * This is the canonical source of truth for the form builder.
 */
@Data
public class FormSchema {
    @JsonProperty("$schema")
    private String schema = "http://json-schema.org/draft-07/schema#";
    
    private String type = "object";
    private String title = "Untitled Form";
    private String description = "";
    private List<Field> fields = new ArrayList<>();
    private int version = 1;
    
    /**
     * Field - Represents a single form field.
     */
    @Data
    public static class Field {
        private String id;
        private String type;
        private String label;
        private boolean required = false;
        private String placeholder = "";
        private List<String> options = new ArrayList<>();
        private int order = 0;
    }
}
