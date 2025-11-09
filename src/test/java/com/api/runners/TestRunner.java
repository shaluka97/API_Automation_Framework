package com.api.runners;

import org.junit.platform.suite.api.*;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Main Test Runner for executing all Cucumber scenarios
 * Configured with JUnit 5 Platform Suite
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, 
    value = "pretty, html:target/cucumber-reports/cucumber.html, " +
            "json:target/cucumber-reports/cucumber.json, " +
            "junit:target/cucumber-reports/cucumber.xml, " +
            "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:, " +
            "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, 
    value = "com.api.stepdefinitions, com.api.hooks")
@ConfigurationParameter(key = FEATURES_PROPERTY_NAME, 
    value = "src/test/resources/features")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, 
    value = "@api")
@ConfigurationParameter(key = PLUGIN_PUBLISH_QUIET_PROPERTY_NAME, 
    value = "true")
@ConfigurationParameter(key = ANSI_COLORS_DISABLED_PROPERTY_NAME, 
    value = "false")
@ConfigurationParameter(key = EXECUTION_DRY_RUN_PROPERTY_NAME, 
    value = "false")
public class TestRunner {
    // This class will remain empty. 
    // It's used only as a holder for the above annotations.
}
