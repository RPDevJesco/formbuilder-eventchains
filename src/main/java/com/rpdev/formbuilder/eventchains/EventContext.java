package com.rpdev.formbuilder.eventchains;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * EventContext - Shared data container that flows through the event chain.
 * Enables communication between sequential events.
 */
public class EventContext {
    private final Map<String, Object> data;

    public EventContext() {
        this.data = new HashMap<>();
    }

    public EventContext(Map<String, Object> initialData) {
        this.data = new HashMap<>(initialData);
    }

    /**
     * Get a value from the context with type casting.
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        Object value = data.get(key);
        if (value == null) {
            return Optional.empty();
        }
        if (type.isInstance(value)) {
            return Optional.of((T) value);
        }
        throw new ClassCastException("Value for key '" + key + "' is not of type " + type.getName());
    }

    /**
     * Get a value from the context without type checking.
     */
    public Object get(String key) {
        return data.get(key);
    }

    /**
     * Set a value in the context.
     */
    public EventContext set(String key, Object value) {
        data.put(key, value);
        return this;
    }

    /**
     * Check if a key exists in the context.
     */
    public boolean has(String key) {
        return data.containsKey(key);
    }

    /**
     * Remove a key from the context.
     */
    public EventContext remove(String key) {
        data.remove(key);
        return this;
    }

    /**
     * Clear all data from the context.
     */
    public void clear() {
        data.clear();
    }

    /**
     * Get all keys in the context.
     */
    public Iterable<String> keys() {
        return data.keySet();
    }

    /**
     * Get a copy of the internal data map.
     */
    public Map<String, Object> toMap() {
        return new HashMap<>(data);
    }

    @Override
    public String toString() {
        return "EventContext{" + data + "}";
    }
}
