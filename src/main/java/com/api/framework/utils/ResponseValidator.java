package com.api.framework.utils;

import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Utility class for validating API responses
 */
public class ResponseValidator {
    
    private final Response response;
    
    public ResponseValidator(Response response) {
        this.response = response;
    }
    
    /**
     * Validate status code
     */
    public ResponseValidator validateStatusCode(int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        Assertions.assertEquals(expectedStatusCode, actualStatusCode,
                "Expected status code " + expectedStatusCode + " but got " + actualStatusCode);
        return this;
    }
    
    /**
     * Validate status code is in range
     */
    public ResponseValidator validateStatusCodeInRange(int minCode, int maxCode) {
        int actualStatusCode = response.getStatusCode();
        Assertions.assertTrue(actualStatusCode >= minCode && actualStatusCode <= maxCode,
                "Status code " + actualStatusCode + " is not in range [" + minCode + ", " + maxCode + "]");
        return this;
    }
    
    /**
     * Validate response time is within limit (in milliseconds)
     */
    public ResponseValidator validateResponseTime(long maxTimeInMs) {
        long actualTime = response.getTime();
        Assertions.assertTrue(actualTime <= maxTimeInMs,
                "Response time " + actualTime + "ms exceeded maximum " + maxTimeInMs + "ms");
        return this;
    }
    
    /**
     * Validate response header exists
     */
    public ResponseValidator validateHeaderExists(String headerName) {
        String headerValue = response.getHeader(headerName);
        Assertions.assertNotNull(headerValue, "Header '" + headerName + "' not found in response");
        return this;
    }
    
    /**
     * Validate response header value
     */
    public ResponseValidator validateHeaderValue(String headerName, String expectedValue) {
        String actualValue = response.getHeader(headerName);
        Assertions.assertEquals(expectedValue, actualValue,
                "Header '" + headerName + "' expected value '" + expectedValue + "' but got '" + actualValue + "'");
        return this;
    }
    
    /**
     * Validate response contains specific text
     */
    public ResponseValidator validateResponseContains(String expectedText) {
        String responseBody = response.getBody().asString();
        Assertions.assertTrue(responseBody.contains(expectedText),
                "Response body does not contain expected text: " + expectedText);
        return this;
    }
    
    /**
     * Validate JSON path exists
     */
    public ResponseValidator validateJsonPathExists(String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        Assertions.assertNotNull(value, "JSON path '" + jsonPath + "' not found in response");
        return this;
    }
    
    /**
     * Validate JSON path value
     */
    public ResponseValidator validateJsonPathValue(String jsonPath, Object expectedValue) {
        Object actualValue = response.jsonPath().get(jsonPath);
        Assertions.assertEquals(expectedValue, actualValue,
                "JSON path '" + jsonPath + "' expected '" + expectedValue + "' but got '" + actualValue + "'");
        return this;
    }
    
    /**
     * Validate JSON path value is not null
     */
    public ResponseValidator validateJsonPathNotNull(String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        Assertions.assertNotNull(value, "JSON path '" + jsonPath + "' is null");
        return this;
    }
    
    /**
     * Validate JSON array size
     */
    public ResponseValidator validateJsonArraySize(String jsonPath, int expectedSize) {
        List<?> list = response.jsonPath().getList(jsonPath);
        Assertions.assertEquals(expectedSize, list.size(),
                "JSON array at '" + jsonPath + "' expected size " + expectedSize + " but got " + list.size());
        return this;
    }
    
    /**
     * Validate JSON array is not empty
     */
    public ResponseValidator validateJsonArrayNotEmpty(String jsonPath) {
        List<?> list = response.jsonPath().getList(jsonPath);
        Assertions.assertFalse(list.isEmpty(), "JSON array at '" + jsonPath + "' is empty");
        return this;
    }
    
    /**
     * Validate response against JSON schema file
     */
    public ResponseValidator validateSchema(String schemaFilePath) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchema(new File(schemaFilePath)));
        return this;
    }
    
    /**
     * Validate response against JSON schema from classpath
     */
    public ResponseValidator validateSchemaFromClasspath(String schemaPath) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(schemaPath));
        return this;
    }
    
    /**
     * Validate content type
     */
    public ResponseValidator validateContentType(String expectedContentType) {
        String actualContentType = response.getContentType();
        Assertions.assertTrue(actualContentType.contains(expectedContentType),
                "Expected content type to contain '" + expectedContentType + "' but got '" + actualContentType + "'");
        return this;
    }

    /**
     * Validate response body is empty
     */
    public ResponseValidator validateResponseBodyIsEmpty() {
        String responseBody = response.getBody().asString();
        Assertions.assertTrue(responseBody == null || responseBody.trim().isEmpty(),
                "Expected response body to be empty but got: " + responseBody);
        return this;
    }

    /**
     * Validate response body is not empty
     */
    public ResponseValidator validateResponseBodyIsNotEmpty() {
        String responseBody = response.getBody().asString();
        Assertions.assertFalse(responseBody == null || responseBody.trim().isEmpty(),
                "Expected response body to not be empty");
        return this;
    }
    
    /**
     * Custom validation using lambda
     */
    public ResponseValidator customValidation(String validationName, 
                                               java.util.function.Consumer<Response> validationLogic) {
        try {
            validationLogic.accept(response);
        } catch (Exception e) {
            Assertions.fail("Custom validation '" + validationName + "' failed: " + e.getMessage());
        }
        return this;
    }
    
    /**
     * Get the underlying response for further operations
     */
    public Response getResponse() {
        return response;
    }
    
    /**
     * Extract value from JSON path
     */
    public <T> T extractValue(String jsonPath, Class<T> type) {
        return response.jsonPath().getObject(jsonPath, type);
    }
    
    /**
     * Extract string value from JSON path
     */
    public String extractString(String jsonPath) {
        return response.jsonPath().getString(jsonPath);
    }
    
    /**
     * Extract integer value from JSON path
     */
    public Integer extractInt(String jsonPath) {
        return response.jsonPath().getInt(jsonPath);
    }
    
    /**
     * Extract list from JSON path
     */
    public <T> List<T> extractList(String jsonPath) {
        return response.jsonPath().getList(jsonPath);
    }
    
    /**
     * Extract map from JSON path
     */
    public Map<String, Object> extractMap(String jsonPath) {
        return response.jsonPath().getMap(jsonPath);
    }
}
