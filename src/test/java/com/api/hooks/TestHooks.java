package com.api.hooks;

import com.api.framework.config.ConfigManager;
import com.api.framework.utils.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;

/**
 * Cucumber hooks for test setup and teardown
 */
public class TestHooks {
    
    private final ConfigManager config;
    
    public TestHooks() {
        this.config = ConfigManager.getInstance();
    }
    
    /**
     * Executes before each scenario
     */
    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("========================================");
        System.out.println("Starting Scenario: " + scenario.getName());
        System.out.println("Environment: " + config.getEnvironment());
        System.out.println("Base URL: " + config.getBaseUrl());
        System.out.println("========================================");
        
        // Clear any previous scenario context
        ScenarioContext.clearContext();
        
        // Set RestAssured base configuration
        RestAssured.baseURI = config.getBaseUrl();
        RestAssured.useRelaxedHTTPSValidation();
        
        // Store scenario in context for reference
        ScenarioContext.setContext("scenario", scenario);
    }
    
    /**
     * Executes after each scenario
     */
    @After
    public void afterScenario(Scenario scenario) {
        System.out.println("========================================");
        System.out.println("Completed Scenario: " + scenario.getName());
        System.out.println("Status: " + scenario.getStatus());
        System.out.println("========================================");
        
        // Attach response to report if available
        if (ScenarioContext.getResponse() != null) {
            String responseBody = ScenarioContext.getResponse().getBody().asString();
            if (responseBody != null && !responseBody.isEmpty()) {
                scenario.attach(responseBody, "application/json", "API Response");
            }
        }
        
        // Clear context after scenario
        ScenarioContext.clearContext();
    }
    
    /**
     * Hook for failed scenarios
     */
    @After
    public void afterFailedScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            System.err.println("Scenario FAILED: " + scenario.getName());
            
            // Print context for debugging
            ScenarioContext.printContext();
            
            // You can add additional failure handling here
            // e.g., take screenshots, log additional info, etc.
        }
    }
}
