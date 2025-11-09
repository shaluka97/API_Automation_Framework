package com.api.framework.auth;

import com.api.framework.config.ConfigManager;

/**
 * Factory class to create appropriate authentication handler based on configuration
 */
public class AuthFactory {
    
    /**
     * Get authentication handler based on configured auth type
     * Supported types: none, basic, bearer, oauth2, apikey
     */
    public static AuthenticationManager getAuthHandler() {
        ConfigManager config = ConfigManager.getInstance();
        String authType = config.getAuthType().toLowerCase();
        
        return switch (authType) {
            case "basic" -> new BasicAuthHandler();
            case "bearer" -> new BearerTokenAuthHandler();
            case "oauth2" -> new OAuth2AuthHandler();
            case "apikey" -> new ApiKeyAuthHandler();
            case "none" -> new NoAuthHandler();
            default -> throw new RuntimeException("Unsupported authentication type: " + authType);
        };
    }
    
    /**
     * Get specific authentication handler by type
     */
    public static AuthenticationManager getAuthHandler(String authType) {
        return switch (authType.toLowerCase()) {
            case "basic" -> new BasicAuthHandler();
            case "bearer" -> new BearerTokenAuthHandler();
            case "oauth2" -> new OAuth2AuthHandler();
            case "apikey" -> new ApiKeyAuthHandler();
            case "none" -> new NoAuthHandler();
            default -> throw new RuntimeException("Unsupported authentication type: " + authType);
        };
    }
}
