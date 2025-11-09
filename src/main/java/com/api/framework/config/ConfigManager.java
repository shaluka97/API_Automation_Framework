package com.api.framework.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigManager handles loading and accessing configuration properties
 * for different environments (dev, qa, prod)
 */
public class ConfigManager {
    
    private static ConfigManager instance;
    private Properties properties;
    private String environment;
    
    private ConfigManager() {
        loadProperties();
    }
    
    /**
     * Singleton instance getter
     */
    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * Load properties based on environment
     * Environment is determined by System property 'env' (default: 'qa')
     */
    private void loadProperties() {
        properties = new Properties();
        environment = System.getProperty("env", "qa").toLowerCase();
        
        String configPath = "src/test/resources/config/" + environment + ".properties";
        
        try (FileInputStream fis = new FileInputStream(configPath)) {
            properties.load(fis);
            System.out.println("Loaded configuration for environment: " + environment);
        } catch (IOException e) {
            System.err.println("Failed to load properties file: " + configPath);
            throw new RuntimeException("Configuration file not found: " + configPath, e);
        }
    }
    
    /**
     * Get property value by key
     */
    public String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found in " + environment + ".properties");
        }
        return value;
    }
    
    /**
     * Get property with default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Get base URL for API
     */
    public String getBaseUrl() {
        return getProperty("base.url");
    }
    
    /**
     * Get API timeout in seconds
     */
    public int getTimeout() {
        return Integer.parseInt(getProperty("api.timeout", "30"));
    }
    
    /**
     * Get current environment name
     */
    public String getEnvironment() {
        return environment;
    }
    
    /**
     * Get authentication type
     */
    public String getAuthType() {
        return getProperty("auth.type", "none");
    }
    
    /**
     * Get username for authentication
     */
    public String getUsername() {
        return getProperty("auth.username", "");
    }
    
    /**
     * Get password for authentication
     */
    public String getPassword() {
        return getProperty("auth.password", "");
    }
    
    /**
     * Get API key
     */
    public String getApiKey() {
        return getProperty("auth.api.key", "");
    }
    
    /**
     * Get bearer token
     */
    public String getBearerToken() {
        return getProperty("auth.bearer.token", "");
    }
    
    /**
     * Get OAuth2 client ID
     */
    public String getOAuthClientId() {
        return getProperty("auth.oauth.client.id", "");
    }
    
    /**
     * Get OAuth2 client secret
     */
    public String getOAuthClientSecret() {
        return getProperty("auth.oauth.client.secret", "");
    }
    
    /**
     * Get OAuth2 token URL
     */
    public String getOAuthTokenUrl() {
        return getProperty("auth.oauth.token.url", "");
    }
}
