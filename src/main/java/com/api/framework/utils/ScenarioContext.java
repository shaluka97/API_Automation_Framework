package com.api.framework.utils;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Context class for sharing data between Cucumber step definitions
 * Thread-safe implementation for parallel execution
 */
public class ScenarioContext {
    
    private static final ThreadLocal<Map<String, Object>> context = 
            ThreadLocal.withInitial(HashMap::new);
    
    private static final ThreadLocal<Response> response = new ThreadLocal<>();
    
    /**
     * Store a value in context
     */
    public static void setContext(String key, Object value) {
        context.get().put(key, value);
    }
    
    /**
     * Retrieve a value from context
     */
    public static Object getContext(String key) {
        return context.get().get(key);
    }
    
    /**
     * Retrieve a value from context with type casting
     */
    @SuppressWarnings("unchecked")
    public static <T> T getContext(String key, Class<T> type) {
        return (T) context.get().get(key);
    }
    
    /**
     * Check if key exists in context
     */
    public static boolean containsKey(String key) {
        return context.get().containsKey(key);
    }
    
    /**
     * Remove a value from context
     */
    public static void removeContext(String key) {
        context.get().remove(key);
    }
    
    /**
     * Clear all context data
     */
    public static void clearContext() {
        context.get().clear();
        response.remove();
    }
    
    /**
     * Set the current API response
     */
    public static void setResponse(Response apiResponse) {
        response.set(apiResponse);
    }
    
    /**
     * Get the current API response
     */
    public static Response getResponse() {
        return response.get();
    }
    
    /**
     * Get all context data
     */
    public static Map<String, Object> getAllContext() {
        return new HashMap<>(context.get());
    }
    
    /**
     * Get context size
     */
    public static int getContextSize() {
        return context.get().size();
    }
    
    /**
     * Print all context data (for debugging)
     */
    public static void printContext() {
        System.out.println("=== Scenario Context ===");
        context.get().forEach((key, value) -> 
            System.out.println(key + " : " + value));
        System.out.println("=======================");
    }
}
