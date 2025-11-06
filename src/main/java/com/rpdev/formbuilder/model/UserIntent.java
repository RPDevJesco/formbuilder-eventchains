package com.rpdev.formbuilder.model;

import lombok.Data;

/**
 * UserIntent - Represents a user action in the form builder UI.
 */
@Data
public class UserIntent {
    private String action;
    private String fieldId;
    private String fieldType;
    private String label;
    private Boolean required;
    private Integer newPosition;
    private String placeholder;
    private java.util.List<String> options;
}
