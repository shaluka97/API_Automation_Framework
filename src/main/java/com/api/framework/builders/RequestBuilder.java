package com.api.framework.builders;

import com.api.framework.auth.AuthFactory;
import com.api.framework.auth.AuthenticationManager;
import com.api.framework.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.util.Map;

/**
 * Builder class for constructing and executing REST API requests
 */
public class RequestBuilder {

    private RequestSpecification requestSpec;
    private final ConfigManager config;
    private AuthenticationManager authManager;
    private String customBaseUrl;

    public RequestBuilder() {
        this.config = ConfigManager.getInstance();
        // Set default base URL from config
        RestAssured.baseURI = config.getBaseUrl();
        this.requestSpec = RestAssured.given();
        this.authManager = AuthFactory.getAuthHandler();
        this.customBaseUrl = null;

        // Set default configurations
        this.requestSpec
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }
    
    /**
     * Apply authentication to the request
     */
    public RequestBuilder withAuth() {
        this.requestSpec = authManager.applyAuth(this.requestSpec);
        return this;
    }
    
    /**
     * Apply specific authentication type
     */
    public RequestBuilder withAuth(String authType) {
        AuthenticationManager specificAuth = AuthFactory.getAuthHandler(authType);
        this.requestSpec = specificAuth.applyAuth(this.requestSpec);
        return this;
    }

    /**
     * Apply Basic authentication with custom credentials
     */
    public RequestBuilder withBasicAuth(String username, String password) {
        this.requestSpec.auth().preemptive().basic(username, password);
        return this;
    }

    /**
     * Apply Bearer token authentication with custom token
     */
    public RequestBuilder withBearerToken(String token) {
        this.requestSpec.header("Authorization", "Bearer " + token);
        return this;
    }

    /**
     * Apply API Key authentication with custom key
     */
    public RequestBuilder withApiKey(String headerName, String apiKey) {
        this.requestSpec.header(headerName, apiKey);
        return this;
    }

    /**
     * Apply OAuth2 authentication with custom token
     */
    public RequestBuilder withOAuth2Token(String token) {
        this.requestSpec.auth().oauth2(token);
        return this;
    }

    /**
     * Set custom base URL for this request
     * Overrides the environment configuration
     */
    public RequestBuilder withBaseUrl(String baseUrl) {
        this.customBaseUrl = baseUrl;
        this.requestSpec.baseUri(baseUrl);
        return this;
    }
    
    /**
     * Set request headers
     */
    public RequestBuilder withHeaders(Map<String, String> headers) {
        this.requestSpec.headers(headers);
        return this;
    }
    
    /**
     * Set a single header
     */
    public RequestBuilder withHeader(String key, String value) {
        this.requestSpec.header(key, value);
        return this;
    }
    
    /**
     * Set query parameters
     */
    public RequestBuilder withQueryParams(Map<String, ?> queryParams) {
        this.requestSpec.queryParams(queryParams);
        return this;
    }
    
    /**
     * Set a single query parameter
     */
    public RequestBuilder withQueryParam(String key, Object value) {
        this.requestSpec.queryParam(key, value);
        return this;
    }
    
    /**
     * Set path parameters
     */
    public RequestBuilder withPathParams(Map<String, ?> pathParams) {
        this.requestSpec.pathParams(pathParams);
        return this;
    }
    
    /**
     * Set a single path parameter
     */
    public RequestBuilder withPathParam(String key, Object value) {
        this.requestSpec.pathParam(key, value);
        return this;
    }
    
    /**
     * Set request body as Object (will be serialized to JSON)
     */
    public RequestBuilder withBody(Object body) {
        this.requestSpec.body(body);
        return this;
    }
    
    /**
     * Set request body as String
     */
    public RequestBuilder withBody(String body) {
        this.requestSpec.body(body);
        return this;
    }
    
    /**
     * Set request body from file
     */
    public RequestBuilder withBodyFromFile(String filePath) {
        this.requestSpec.body(new File(filePath));
        return this;
    }
    
    /**
     * Set content type
     */
    public RequestBuilder withContentType(ContentType contentType) {
        this.requestSpec.contentType(contentType);
        return this;
    }
    
    /**
     * Set content type
     */
    public RequestBuilder withContentType(String contentType) {
        this.requestSpec.contentType(contentType);
        return this;
    }
    
    /**
     * Add form parameters (for form data)
     */
    public RequestBuilder withFormParams(Map<String, ?> formParams) {
        this.requestSpec.formParams(formParams);
        return this;
    }
    
    /**
     * Add a file to multipart request
     */
    public RequestBuilder withMultipart(String controlName, File file) {
        this.requestSpec.multiPart(controlName, file);
        return this;
    }
    
    /**
     * Set base path for the request
     */
    public RequestBuilder withBasePath(String basePath) {
        this.requestSpec.basePath(basePath);
        return this;
    }
    
    /**
     * Enable or disable URL encoding
     */
    public RequestBuilder urlEncodingEnabled(boolean enabled) {
        this.requestSpec.urlEncodingEnabled(enabled);
        return this;
    }
    
    /**
     * Execute GET request
     */
    public Response get(String endpoint) {
        return requestSpec.get(endpoint).then().log().all().extract().response();
    }
    
    /**
     * Execute POST request
     */
    public Response post(String endpoint) {
        return requestSpec.post(endpoint).then().log().all().extract().response();
    }
    
    /**
     * Execute PUT request
     */
    public Response put(String endpoint) {
        return requestSpec.put(endpoint).then().log().all().extract().response();
    }
    
    /**
     * Execute PATCH request
     */
    public Response patch(String endpoint) {
        return requestSpec.patch(endpoint).then().log().all().extract().response();
    }
    
    /**
     * Execute DELETE request
     */
    public Response delete(String endpoint) {
        return requestSpec.delete(endpoint).then().log().all().extract().response();
    }
    
    /**
     * Get the underlying RequestSpecification for advanced customization
     */
    public RequestSpecification getRequestSpec() {
        return requestSpec;
    }
    
    /**
     * Reset the request builder to default state
     */
    public RequestBuilder reset() {
        this.requestSpec = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
        return this;
    }
}
