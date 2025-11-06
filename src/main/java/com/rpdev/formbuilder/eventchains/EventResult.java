package com.rpdev.formbuilder.eventchains;

import lombok.Getter;

/**
 * EventResult - Represents the outcome of an event execution.
 */
@Getter
public class EventResult {
    private final boolean success;
    private final String message;
    private final String errorCode;

    private EventResult(boolean success, String message, String errorCode) {
        this.success = success;
        this.message = message;
        this.errorCode = errorCode;
    }

    /**
     * Create a success result.
     */
    public static EventResult ok() {
        return new EventResult(true, null, null);
    }

    /**
     * Create a success result with a message.
     */
    public static EventResult ok(String message) {
        return new EventResult(true, message, null);
    }

    /**
     * Create a failure result.
     */
    public static EventResult fail(String message) {
        return new EventResult(false, message, "ERROR");
    }

    /**
     * Create a failure result with error code.
     */
    public static EventResult fail(String message, String errorCode) {
        return new EventResult(false, message, errorCode);
    }

    @Override
    public String toString() {
        if (success) {
            return "EventResult{success=true" + (message != null ? ", message='" + message + "'" : "") + "}";
        } else {
            return "EventResult{success=false, message='" + message + "', errorCode='" + errorCode + "'}";
        }
    }
}
