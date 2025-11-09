package com.api.framework.auth;

import com.api.framework.config.ConfigManager;
import io.restassured.specification.RequestSpecification;

/**
 * Handler for Basic Authentication
 */
public class BasicAuthHandler implements AuthenticationManager {
    
    private final ConfigManager config;
    
    public BasicAuthHandler() {
        this.config = ConfigManager.getInstance();
    }
    
    @Override
    public RequestSpecification applyAuth(RequestSpecification requestSpec) {
        String username = config.getUsername();
        String password = config.getPassword();
        
        if (username.isEmpty() || password.isEmpty()) {
            throw new RuntimeException("Username or password not configured for Basic Auth");
        }
        
        return requestSpec.auth().preemptive().basic(username, password);
    }
    
    @Override
    public String getAuthType() {
        return "Basic";
    }
}
