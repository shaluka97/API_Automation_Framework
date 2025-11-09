package com.api.runners;

import org.junit.platform.suite.api.*;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Smoke Test Runner for executing critical smoke test scenarios
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, 
    value = "pretty, html:target/cucumber-reports/smoke-tests.html, " +
            "json:target/cucumber-reports/smoke-tests.json, " +
            "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, 
    value = "com.api.stepdefinitions, com.api.hooks")
@ConfigurationParameter(key = FEATURES_PROPERTY_NAME, 
    value = "src/test/resources/features")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, 
    value = "@smoke")
@ConfigurationParameter(key = PLUGIN_PUBLISH_QUIET_PROPERTY_NAME, 
    value = "true")
public class SmokeTestRunner {
}
