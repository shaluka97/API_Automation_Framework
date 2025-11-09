package com.api.framework.auth;

import io.restassured.specification.RequestSpecification;

/**
 * Interface for different authentication strategies
 */
public interface AuthenticationManager {
    
    /**
     * Apply authentication to the request specification
     * @param requestSpec The RestAssured request specification
     * @return The modified request specification with authentication
     */
    RequestSpecification applyAuth(RequestSpecification requestSpec);
    
    /**
     * Get authentication type name
     * @return String representing the auth type
     */
    String getAuthType();
}
