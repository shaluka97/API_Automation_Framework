package com.api.framework.auth;

import com.api.framework.config.ConfigManager;
import io.restassured.specification.RequestSpecification;

/**
 * Handler for API Key Authentication
 */
public class ApiKeyAuthHandler implements AuthenticationManager {
    
    private final ConfigManager config;
    private final String headerName;
    
    public ApiKeyAuthHandler() {
        this.config = ConfigManager.getInstance();
        this.headerName = config.getProperty("auth.api.key.header", "X-API-Key");
    }
    
    public ApiKeyAuthHandler(String headerName) {
        this.config = ConfigManager.getInstance();
        this.headerName = headerName;
    }
    
    @Override
    public RequestSpecification applyAuth(RequestSpecification requestSpec) {
        String apiKey = config.getApiKey();
        
        if (apiKey.isEmpty()) {
            throw new RuntimeException("API Key not configured");
        }
        
        return requestSpec.header(headerName, apiKey);
    }
    
    @Override
    public String getAuthType() {
        return "ApiKey";
    }
}
