package com.api.framework.auth;

import com.api.framework.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Handler for OAuth2 Authentication (Client Credentials Flow)
 */
public class OAuth2AuthHandler implements AuthenticationManager {
    
    private final ConfigManager config;
    private String accessToken;
    private long tokenExpiryTime;
    
    public OAuth2AuthHandler() {
        this.config = ConfigManager.getInstance();
    }
    
    @Override
    public RequestSpecification applyAuth(RequestSpecification requestSpec) {
        // Check if token is expired or not fetched yet
        if (accessToken == null || System.currentTimeMillis() >= tokenExpiryTime) {
            fetchAccessToken();
        }
        
        return requestSpec.header("Authorization", "Bearer " + accessToken);
    }
    
    /**
     * Fetch OAuth2 access token using client credentials
     */
    private void fetchAccessToken() {
        String clientId = config.getOAuthClientId();
        String clientSecret = config.getOAuthClientSecret();
        String tokenUrl = config.getOAuthTokenUrl();
        
        if (clientId.isEmpty() || clientSecret.isEmpty() || tokenUrl.isEmpty()) {
            throw new RuntimeException("OAuth2 credentials not properly configured");
        }
        
        Response response = RestAssured
                .given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", clientId)
                .formParam("client_secret", clientSecret)
                .post(tokenUrl);
        
        if (response.getStatusCode() == 200) {
            accessToken = response.jsonPath().getString("access_token");
            int expiresIn = response.jsonPath().getInt("expires_in");
            
            // Set expiry time (with 5 minute buffer)
            tokenExpiryTime = System.currentTimeMillis() + ((expiresIn - 300) * 1000L);
            
            System.out.println("OAuth2 token fetched successfully. Expires in: " + expiresIn + " seconds");
        } else {
            throw new RuntimeException("Failed to fetch OAuth2 token. Status: " + 
                    response.getStatusCode() + ", Response: " + response.asString());
        }
    }
    
    @Override
    public String getAuthType() {
        return "OAuth2";
    }
    
    /**
     * Force refresh the access token
     */
    public void refreshToken() {
        fetchAccessToken();
    }
}
