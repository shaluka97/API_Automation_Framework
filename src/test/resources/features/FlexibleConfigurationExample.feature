@api @flexible-config
Feature: Flexible Base URL and Authentication Configuration
  As a QA Engineer
  I want to configure base URL and authentication at test level
  So that I can test multiple environments and auth methods in the same test suite

  @custom-base-url
  Scenario: Test API with custom base URL
    Given I set base URL to "https://reqres.in"
    And I use bearer token "custom_token_12345"
    When I send GET request to "/api/users/1"
    Then the response status code should be 200
    And the JSON path "data.id" should be "1"

  @custom-basic-auth
  Scenario: Test API with custom basic authentication
    Given I set base URL to "https://httpbin.org"
    And I use basic authentication with username "testuser" and password "testpass"
    When I send GET request to "/basic-auth/testuser/testpass"
    Then the response status code should be 200
    And the JSON path "authenticated" should be "true"

  @custom-bearer-token
  Scenario: Test API with custom bearer token
    Given I set base URL to "https://reqres.in"
    And I use bearer token "my_custom_bearer_token_xyz"
    When I send GET request to "/api/users/2"
    Then the response status code should be 200
    And the JSON path "data.id" should be "2"

  @custom-api-key
  Scenario: Test API with custom API key
    Given I set base URL to "https://api.example.com"
    And I use API key "my_api_key_123" with header "X-API-Key"
    When I send GET request to "/api/data"
    Then the response status code should be in range 200 to 299

  @multiple-environments
  Scenario Outline: Test multiple environments in same test suite
    Given I set base URL to "<baseUrl>"
    And I use bearer token "<token>"
    When I send GET request to "<endpoint>"
    Then the response status code should be 200

    Examples:
      | baseUrl                    | token              | endpoint       |
      | https://dev-api.example.com| dev_token_123      | /api/users/1   |
      | https://qa-api.example.com | qa_token_456       | /api/users/1   |
      | https://staging-api.example.com | staging_token_789 | /api/users/1   |

  @oauth2-custom
  Scenario: Test API with custom OAuth2 token
    Given I set base URL to "https://api.secure-service.com"
    And I use OAuth2 token "oauth2_access_token_xyz"
    When I send GET request to "/api/protected/resource"
    Then the response status code should be in range 200 to 299

  @mixed-auth-methods
  Scenario: Test different APIs with different auth in same scenario
    # First API with Basic Auth
    Given I set base URL to "https://api.service-one.com"
    And I use basic authentication with username "user1" and password "pass1"
    When I send GET request to "/api/data"
    Then the response status code should be 200
    And I save the response value from "id" as "firstApiId"

    # Second API with Bearer Token (new request builder instance)
    Given I set base URL to "https://api.service-two.com"
    And I use bearer token "bearer_token_for_service_2"
    When I send POST request to "/api/import"
    Then the response status code should be 201

  @environment-override
  Scenario: Override environment configuration for specific test
    # This test will use custom configuration instead of qa.properties
    Given I set base URL to "https://custom-test-server.com"
    And I use API key "special_test_api_key" with header "Authorization"
    When I send GET request to "/api/health"
    Then the response status code should be 200
    And the JSON path "status" should be "healthy"

  @dynamic-url-construction
  Scenario: Test with dynamically constructed base URL
    Given I set base URL to "https://region-us-east.api.example.com"
    And I use bearer token "regional_token_123"
    When I send GET request to "/api/regional-data"
    Then the response status code should be 200

  @no-auth-custom-url
  Scenario: Test public API with custom base URL and no authentication
    Given I set base URL to "https://jsonplaceholder.typicode.com"
    When I send GET request to "/posts/1"
    Then the response status code should be 200
    And the JSON path "userId" should be "1"
    And the JSON path "id" should be "1"
    And the JSON path "title" should not be null