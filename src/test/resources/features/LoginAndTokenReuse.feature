@api @authentication @token-reuse
Feature: Login and Token Reuse
  As a QA Engineer
  I want to login and save the authentication token
  So that I can reuse it in subsequent API calls

  @login-and-reuse-token
  Scenario: Login and reuse token for subsequent requests
    # Step 1: Login and get token
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And the JSON path "token" should not be null
    And I save the response value from "token" as "authToken"

    # Step 2: Use the saved token for authenticated request
    Given I use saved value "authToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200
    And the JSON path "data.id" should be "2"

  @login-token-multiple-requests
  Scenario: Login once and reuse token for multiple API calls
    # Login and save token
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "sessionToken"

    # First authenticated request
    Given I use saved value "sessionToken" as bearer token
    When I send GET request to "/api/users/1"
    Then the response status code should be 200
    And I save the response value from "data.id" as "userId"

    # Second authenticated request using same token
    Given I use saved value "sessionToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200

    # Third authenticated request - POST with same token
    Given I use saved value "sessionToken" as bearer token
    And I set request body:
      """
      {
        "name": "John Doe",
        "job": "QA Engineer"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And the JSON path "name" should be "John Doe"

  @oauth-token-from-response
  Scenario: Get OAuth token and use for API access
    # Get OAuth token
    Given I set base URL to "https://auth-server.example.com"
    And I set request body:
      """
      {
        "client_id": "my_client_id",
        "client_secret": "my_client_secret",
        "grant_type": "client_credentials"
      }
      """
    When I send POST request to "/oauth/token"
    Then the response status code should be 200
    And I save the response value from "access_token" as "oauthToken"

    # Use OAuth token for API request
    Given I set base URL to "https://api.example.com"
    And I use saved value "oauthToken" as bearer token
    When I send GET request to "/api/protected/resource"
    Then the response status code should be in range 200 to 299

  @api-key-from-login
  Scenario: Login to get API key and use it in subsequent requests
    # Login to get API key
    Given I set base URL to "https://api.example.com"
    And I use basic authentication with username "admin" and password "admin123"
    When I send POST request to "/auth/api-key"
    Then the response status code should be 200
    And I save the response value from "api_key" as "myApiKey"

    # Use saved API key for requests
    Given I use saved value "myApiKey" as API key with header "X-API-Key"
    When I send GET request to "/api/data"
    Then the response status code should be 200

  @custom-header-token
  Scenario: Save and reuse custom authentication header
    # Login and get custom token
    Given I set base URL to "https://custom-api.example.com"
    And I set request body:
      """
      {
        "username": "testuser",
        "password": "testpass"
      }
      """
    When I send POST request to "/authenticate"
    Then the response status code should be 200
    And I save the response value from "auth_token" as "customToken"

    # Use custom token as header
    Given I use saved value "customToken" as header "X-Custom-Auth-Token"
    When I send GET request to "/api/secure/data"
    Then the response status code should be 200

  @session-based-auth
  Scenario: Login and use session ID for subsequent calls
    # Login and get session ID
    Given I set base URL to "https://session-api.example.com"
    And I set request body:
      """
      {
        "username": "sessionuser",
        "password": "sessionpass"
      }
      """
    When I send POST request to "/login"
    Then the response status code should be 200
    And I save the response value from "session_id" as "sessionId"

    # Use session ID as header
    Given I use saved value "sessionId" as header "X-Session-ID"
    When I send GET request to "/api/user/profile"
    Then the response status code should be 200

  @refresh-token-workflow
  Scenario: Login, use token, refresh when expired, and continue
    # Initial login
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "accessToken"

    # Use access token
    Given I use saved value "accessToken" as bearer token
    When I send GET request to "/api/users/1"
    Then the response status code should be 200

    # Simulate token refresh (if needed)
    # In real scenario, you would detect 401 and refresh
    Given I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "newAccessToken"

    # Use new token
    Given I use saved value "newAccessToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200

  @multi-user-tokens
  Scenario: Login with multiple users and use different tokens
    # Login as first user
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "email": "user1@example.com",
        "password": "password1"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "user1Token"

    # Login as second user
    Given I set request body:
      """
      {
        "email": "user2@example.com",
        "password": "password2"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "user2Token"

    # Use first user's token
    Given I use saved value "user1Token" as bearer token
    When I send GET request to "/api/users/1"
    Then the response status code should be 200

    # Switch to second user's token
    Given I use saved value "user2Token" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200

  @complete-user-journey
  Scenario: Complete user journey - Register, Login, Access Resources
    Given I set base URL to "https://reqres.in"

    # Step 1: Register user
    And I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "pistol"
      }
      """
    When I send POST request to "/api/register"
    Then the response status code should be 200
    And I save the response value from "token" as "registrationToken"

    # Step 2: Login with registered credentials
    Given I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "loginToken"

    # Step 3: Access user data with login token
    Given I use saved value "loginToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200
    And the JSON path "data.email" should not be null

    # Step 4: Create resource with authentication
    Given I use saved value "loginToken" as bearer token
    And I set request body:
      """
      {
        "name": "My Resource",
        "data": "Important Data"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And I save the response value from "id" as "resourceId"
    And I print the response

  @token-from-nested-json
  Scenario: Extract and use token from nested JSON response
    # Login and get token from nested response
    Given I set base URL to "https://api.example.com"
    And I set request body:
      """
      {
        "username": "testuser",
        "password": "testpass"
      }
      """
    When I send POST request to "/auth/login"
    Then the response status code should be 200
    And I save the response value from "data.authentication.access_token" as "nestedToken"

    # Use the nested token
    Given I use saved value "nestedToken" as bearer token
    When I send GET request to "/api/profile"
    Then the response status code should be 200