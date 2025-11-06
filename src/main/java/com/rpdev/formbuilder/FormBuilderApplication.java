package com.rpdev.formbuilder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * FormBuilderApplication - Main Spring Boot application.
 * Demonstrates EventChains pattern for Visual Builder with two-way JSON/UI sync.
 */
@SpringBootApplication
public class FormBuilderApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FormBuilderApplication.class, args);
    }
}
