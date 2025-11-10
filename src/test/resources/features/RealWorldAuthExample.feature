@api @real-world @authentication
Feature: Real World Authentication and API Testing
  Demonstrating practical authentication workflows commonly used in API testing

  Background:
    Given I set base URL to "https://reqres.in"

  @simple-login-and-use
  Scenario: Simple login flow - Get token and use it
    # Login to get authentication token
    Given I set request body:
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
    And I print the response

    # Now use the token for all subsequent requests
    Given I use saved value "authToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200
    And the JSON path "data" should not be null

  @data-driven-login
  Scenario Outline: Login with different users and access their data
    # Login with user credentials
    Given I set request body:
      """
      {
        "email": "<email>",
        "password": "<password>"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "userToken"

    # Access user-specific data
    Given I use saved value "userToken" as bearer token
    When I send GET request to "/api/users/<userId>"
    Then the response status code should be 200
    And the JSON path "data.id" should be "<userId>"

    Examples:
      | email                  | password    | userId |
      | eve.holt@reqres.in    | cityslicka  | 2      |
      | charles.morris@reqres.in | testpass  | 5      |
      | tracey.ramos@reqres.in   | testpass  | 6      |

  @crud-with-authentication
  Scenario: Complete CRUD operations with authentication
    # Login first
    Given I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "sessionToken"

    # CREATE - Add new user (authenticated)
    Given I use saved value "sessionToken" as bearer token
    And I set request body:
      """
      {
        "name": "John Doe",
        "job": "Software Engineer"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And I save the response value from "id" as "createdUserId"
    And the JSON path "name" should be "John Doe"

    # READ - Get the created user
    Given I use saved value "sessionToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200

    # UPDATE - Update the user
    Given I use saved value "sessionToken" as bearer token
    And I set request body:
      """
      {
        "name": "John Doe Updated",
        "job": "Senior Software Engineer"
      }
      """
    When I send PUT request to "/api/users/2"
    Then the response status code should be 200
    And the JSON path "name" should be "John Doe Updated"

    # DELETE - Delete the user
    Given I use saved value "sessionToken" as bearer token
    When I send DELETE request to "/api/users/2"
    Then the response status code should be 204

  @token-per-environment
  Scenario: Login and get tokens for different environments
    # Dev environment login
    Given I set base URL to "https://dev-api.example.com"
    And I use basic authentication with username "dev_user" and password "dev_pass"
    When I send POST request to "/auth/token"
    Then the response status code should be 200
    And I save the response value from "access_token" as "devToken"

    # QA environment login
    Given I set base URL to "https://qa-api.example.com"
    And I use basic authentication with username "qa_user" and password "qa_pass"
    When I send POST request to "/auth/token"
    Then the response status code should be 200
    And I save the response value from "access_token" as "qaToken"

    # Test using Dev token
    Given I set base URL to "https://dev-api.example.com"
    And I use saved value "devToken" as bearer token
    When I send GET request to "/api/users"
    Then the response status code should be 200

  @save-multiple-values
  Scenario: Login and save multiple response values for later use
    # Login and save multiple values
    Given I set request body:
      """
      {
        "email": "eve.holt@reqres.in",
        "password": "cityslicka"
      }
      """
    When I send POST request to "/api/login"
    Then the response status code should be 200
    And I save the response value from "token" as "authToken"

    # Get user details and save multiple fields
    Given I use saved value "authToken" as bearer token
    When I send GET request to "/api/users/2"
    Then the response status code should be 200
    And I save the response value from "data.id" as "userId"
    And I save the response value from "data.email" as "userEmail"
    And I save the response value from "data.first_name" as "firstName"
    And I save the response value from "data.last_name" as "lastName"

    # Use saved values in subsequent requests
    Given I use saved value "authToken" as bearer token
    And I set request body:
      """
      {
        "user_id": "2",
        "action": "profile_update"
      }
      """
    When I send POST request to "/api/activity"
    Then the response status code should be 201