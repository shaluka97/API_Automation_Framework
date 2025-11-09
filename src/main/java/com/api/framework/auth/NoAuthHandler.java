package com.api.framework.auth;

import io.restassured.specification.RequestSpecification;

/**
 * Handler for No Authentication (public APIs)
 */
public class NoAuthHandler implements AuthenticationManager {
    
    @Override
    public RequestSpecification applyAuth(RequestSpecification requestSpec) {
        // No authentication needed
        return requestSpec;
    }
    
    @Override
    public String getAuthType() {
        return "None";
    }
}
