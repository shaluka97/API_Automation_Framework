package com.api.runners;

import org.junit.platform.suite.api.*;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Regression Test Runner for executing all API test scenarios
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, 
    value = "pretty, html:target/cucumber-reports/regression-tests.html, " +
            "json:target/cucumber-reports/regression-tests.json, " +
            "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, 
    value = "com.api.stepdefinitions, com.api.hooks")
@ConfigurationParameter(key = FEATURES_PROPERTY_NAME, 
    value = "src/test/resources/features")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, 
    value = "@api and not @skip")
@ConfigurationParameter(key = PLUGIN_PUBLISH_QUIET_PROPERTY_NAME, 
    value = "true")
@ConfigurationParameter(key = PARALLEL_EXECUTION_ENABLED_PROPERTY_NAME, 
    value = "false")
public class RegressionTestRunner {
}
