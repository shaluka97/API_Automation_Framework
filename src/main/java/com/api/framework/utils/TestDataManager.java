package com.api.framework.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Utility class for managing test data from various sources
 */
public class TestDataManager {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String TEST_DATA_PATH = "src/test/resources/testdata/";
    
    /**
     * Read JSON file and convert to Object
     */
    public static <T> T readJsonFile(String fileName, Class<T> clazz) {
        try {
            File file = new File(TEST_DATA_PATH + fileName);
            return objectMapper.readValue(file, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON file: " + fileName, e);
        }
    }
    
    /**
     * Read JSON file as Map
     */
    public static Map<String, Object> readJsonFileAsMap(String fileName) {
        try {
            File file = new File(TEST_DATA_PATH + fileName);
            return objectMapper.readValue(file, Map.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON file as Map: " + fileName, e);
        }
    }
    
    /**
     * Read JSON file as String
     */
    public static String readJsonFileAsString(String fileName) {
        try {
            File file = new File(TEST_DATA_PATH + fileName);
            return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON file as String: " + fileName, e);
        }
    }
    
    /**
     * Write object to JSON file
     */
    public static void writeJsonFile(String fileName, Object data) {
        try {
            File file = new File(TEST_DATA_PATH + fileName);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write JSON file: " + fileName, e);
        }
    }
    
    /**
     * Convert Object to JSON String
     */
    public static String toJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert object to JSON string", e);
        }
    }
    
    /**
     * Convert JSON String to Object
     */
    public static <T> T fromJsonString(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert JSON string to object", e);
        }
    }
    
    /**
     * Read file from classpath
     */
    public static String readFileFromClasspath(String resourcePath) {
        try {
            return FileUtils.readFileToString(
                    new File(TestDataManager.class.getClassLoader().getResource(resourcePath).getFile()),
                    StandardCharsets.UTF_8
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to read file from classpath: " + resourcePath, e);
        }
    }
    
    /**
     * Replace placeholders in template with actual values
     * Placeholders format: {{placeholder}}
     */
    public static String replacePlaceholders(String template, Map<String, String> replacements) {
        String result = template;
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }
}
