package com.api.framework.auth;

import com.api.framework.config.ConfigManager;
import io.restassured.specification.RequestSpecification;

/**
 * Handler for Bearer Token Authentication
 */
public class BearerTokenAuthHandler implements AuthenticationManager {
    
    private final ConfigManager config;
    
    public BearerTokenAuthHandler() {
        this.config = ConfigManager.getInstance();
    }
    
    @Override
    public RequestSpecification applyAuth(RequestSpecification requestSpec) {
        String token = config.getBearerToken();
        
        if (token.isEmpty()) {
            throw new RuntimeException("Bearer token not configured");
        }
        
        return requestSpec.header("Authorization", "Bearer " + token);
    }
    
    @Override
    public String getAuthType() {
        return "Bearer";
    }
}
