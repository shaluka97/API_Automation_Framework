package com.api.stepdefinitions;

import com.api.framework.builders.RequestBuilder;
import com.api.framework.utils.ResponseValidator;
import com.api.framework.utils.ScenarioContext;
import com.api.framework.utils.TestDataManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Common step definitions for REST API testing
 */
public class CommonStepDefinitions {
    
    private RequestBuilder requestBuilder;
    private Response response;
    
    public CommonStepDefinitions() {
        this.requestBuilder = new RequestBuilder();
    }
    
    // ==================== GIVEN Steps ====================
    
    @Given("I am an authenticated user")
    public void iAmAnAuthenticatedUser() {
        requestBuilder.withAuth();
    }
    
    @Given("I use {string} authentication")
    public void iUseAuthentication(String authType) {
        requestBuilder.withAuth(authType);
    }

    @Given("I set base URL to {string}")
    public void iSetBaseUrlTo(String baseUrl) {
        requestBuilder.withBaseUrl(baseUrl);
        System.out.println("Base URL set to: " + baseUrl);
    }

    @Given("I use basic authentication with username {string} and password {string}")
    public void iUseBasicAuthenticationWithUsernameAndPassword(String username, String password) {
        requestBuilder.withBasicAuth(username, password);
        System.out.println("Basic auth configured for user: " + username);
    }

    @Given("I use bearer token {string}")
    public void iUseBearerToken(String token) {
        requestBuilder.withBearerToken(token);
        System.out.println("Bearer token authentication configured");
    }

    @Given("I use API key {string} with header {string}")
    public void iUseApiKeyWithHeader(String apiKey, String headerName) {
        requestBuilder.withApiKey(headerName, apiKey);
        System.out.println("API Key configured with header: " + headerName);
    }

    @Given("I use OAuth2 token {string}")
    public void iUseOAuth2Token(String token) {
        requestBuilder.withOAuth2Token(token);
        System.out.println("OAuth2 token authentication configured");
    }

    @Given("I set base path to {string}")
    public void iSetBasePathTo(String basePath) {
        requestBuilder.withBasePath(basePath);
    }
    
    @Given("I set header {string} with value {string}")
    public void iSetHeaderWithValue(String headerName, String headerValue) {
        requestBuilder.withHeader(headerName, headerValue);
    }
    
    @Given("I set query parameter {string} with value {string}")
    public void iSetQueryParameterWithValue(String paramName, String paramValue) {
        requestBuilder.withQueryParam(paramName, paramValue);
    }
    
    @Given("I set path parameter {string} with value {string}")
    public void iSetPathParameterWithValue(String paramName, String paramValue) {
        requestBuilder.withPathParam(paramName, paramValue);
    }
    
    @Given("I set request body from file {string}")
    public void iSetRequestBodyFromFile(String fileName) {
        String jsonBody = TestDataManager.readJsonFileAsString(fileName);
        requestBuilder.withBody(jsonBody);
    }
    
    @Given("I set request body:")
    public void iSetRequestBody(String requestBody) {
        requestBuilder.withBody(requestBody);
    }
    
    @Given("I set content type to {string}")
    public void iSetContentTypeTo(String contentType) {
        requestBuilder.withContentType(contentType);
    }
    
    // ==================== WHEN Steps ====================
    
    @When("I send GET request to {string}")
    public void iSendGETRequestTo(String endpoint) {
        response = requestBuilder.get(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    @When("I send POST request to {string}")
    public void iSendPOSTRequestTo(String endpoint) {
        response = requestBuilder.post(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    @When("I send PUT request to {string}")
    public void iSendPUTRequestTo(String endpoint) {
        response = requestBuilder.put(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    @When("I send PATCH request to {string}")
    public void iSendPATCHRequestTo(String endpoint) {
        response = requestBuilder.patch(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    @When("I send DELETE request to {string}")
    public void iSendDELETERequestTo(String endpoint) {
        response = requestBuilder.delete(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    @When("I send GET request to {string} with:")
    public void iSendGETRequestToWith(String endpoint, Map<String, String> queryParams) {
        requestBuilder.withQueryParams(queryParams);
        response = requestBuilder.get(endpoint);
        ScenarioContext.setResponse(response);
    }
    
    // ==================== THEN Steps ====================
    
    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int statusCode) {
        new ResponseValidator(response).validateStatusCode(statusCode);
    }
    
    @Then("the response status code should be in range {int} to {int}")
    public void theResponseStatusCodeShouldBeInRange(int minCode, int maxCode) {
        new ResponseValidator(response).validateStatusCodeInRange(minCode, maxCode);
    }
    
    @Then("the response time should be less than {long} ms")
    public void theResponseTimeShouldBeLessThan(long maxTime) {
        new ResponseValidator(response).validateResponseTime(maxTime);
    }
    
    @Then("the response should contain {string}")
    public void theResponseShouldContain(String expectedText) {
        new ResponseValidator(response).validateResponseContains(expectedText);
    }
    
    @Then("the response header {string} should exist")
    public void theResponseHeaderShouldExist(String headerName) {
        new ResponseValidator(response).validateHeaderExists(headerName);
    }
    
    @Then("the response header {string} should be {string}")
    public void theResponseHeaderShouldBe(String headerName, String expectedValue) {
        new ResponseValidator(response).validateHeaderValue(headerName, expectedValue);
    }
    
    @Then("the JSON path {string} should exist")
    public void theJSONPathShouldExist(String jsonPath) {
        new ResponseValidator(response).validateJsonPathExists(jsonPath);
    }
    
    @Then("the JSON path {string} should be {string}")
    public void theJSONPathShouldBe(String jsonPath, String expectedValue) {
        new ResponseValidator(response).validateJsonPathValue(jsonPath, expectedValue);
    }
    
    @Then("the JSON path {string} should not be null")
    public void theJSONPathShouldNotBeNull(String jsonPath) {
        new ResponseValidator(response).validateJsonPathNotNull(jsonPath);
    }
    
    @Then("the JSON array {string} should have size {int}")
    public void theJSONArrayShouldHaveSize(String jsonPath, int expectedSize) {
        new ResponseValidator(response).validateJsonArraySize(jsonPath, expectedSize);
    }
    
    @Then("the JSON array {string} should not be empty")
    public void theJSONArrayShouldNotBeEmpty(String jsonPath) {
        new ResponseValidator(response).validateJsonArrayNotEmpty(jsonPath);
    }
    
    @Then("the response should match schema {string}")
    public void theResponseShouldMatchSchema(String schemaFileName) {
        new ResponseValidator(response)
                .validateSchemaFromClasspath("schemas/" + schemaFileName);
    }
    
    @Then("the content type should be {string}")
    public void theContentTypeShouldBe(String contentType) {
        new ResponseValidator(response).validateContentType(contentType);
    }

    @Then("the response body should be empty")
    public void theResponseBodyShouldBeEmpty() {
        new ResponseValidator(response).validateResponseBodyIsEmpty();
    }

    @Then("the response body should not be empty")
    public void theResponseBodyShouldNotBeEmpty() {
        new ResponseValidator(response).validateResponseBodyIsNotEmpty();
    }

    // ==================== AND Steps ====================
    
    @And("I save the response value from {string} as {string}")
    public void iSaveTheResponseValueFromAs(String jsonPath, String variableName) {
        String value = new ResponseValidator(response).extractString(jsonPath);
        ScenarioContext.setContext(variableName, value);
        System.out.println("Saved '" + variableName + "' = " + value);
    }
    
    @And("I use saved value {string} as path parameter {string}")
    public void iUseSavedValueAsPathParameter(String variableName, String paramName) {
        String value = ScenarioContext.getContext(variableName, String.class);
        requestBuilder.withPathParam(paramName, value);
    }
    
    @And("I use saved value {string} as query parameter {string}")
    public void iUseSavedValueAsQueryParameter(String variableName, String paramName) {
        String value = ScenarioContext.getContext(variableName, String.class);
        requestBuilder.withQueryParam(paramName, value);
    }

    @And("I use saved value {string} as bearer token")
    public void iUseSavedValueAsBearerToken(String variableName) {
        String token = ScenarioContext.getContext(variableName, String.class);
        requestBuilder.withBearerToken(token);
        System.out.println("Using saved bearer token from variable: " + variableName);
    }

    @And("I use saved value {string} as API key with header {string}")
    public void iUseSavedValueAsApiKeyWithHeader(String variableName, String headerName) {
        String apiKey = ScenarioContext.getContext(variableName, String.class);
        requestBuilder.withApiKey(headerName, apiKey);
        System.out.println("Using saved API key from variable: " + variableName + " with header: " + headerName);
    }

    @And("I use saved value {string} as header {string}")
    public void iUseSavedValueAsHeader(String variableName, String headerName) {
        String value = ScenarioContext.getContext(variableName, String.class);
        requestBuilder.withHeader(headerName, value);
        System.out.println("Using saved value from '" + variableName + "' as header: " + headerName);
    }

    @And("I use saved value {string} for basic authentication username with password {string}")
    public void iUseSavedValueForBasicAuthUsernameWithPassword(String usernameVariable, String password) {
        String username = ScenarioContext.getContext(usernameVariable, String.class);
        requestBuilder.withBasicAuth(username, password);
        System.out.println("Using saved username for basic auth: " + username);
    }

    @And("I wait for {int} seconds")
    public void iWaitForSeconds(int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);
    }
    
    @And("I print the response")
    public void iPrintTheResponse() {
        System.out.println("=== Response Body ===");
        System.out.println(response.getBody().asString());
        System.out.println("===================");
    }
}
