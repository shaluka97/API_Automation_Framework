@api @empty-response
Feature: Empty Response Validation
  As a QA Engineer
  I want to validate empty and non-empty response bodies
  So that I can verify API behavior correctly

  @delete-request-empty-body
  Scenario: Verify DELETE request returns empty body
    Given I set base URL to "https://reqres.in"
    When I send DELETE request to "/api/users/2"
    Then the response status code should be 204
    And the response body should be empty

  @get-request-non-empty-body
  Scenario: Verify GET request returns non-empty body
    Given I set base URL to "https://reqres.in"
    When I send GET request to "/api/users/1"
    Then the response status code should be 200
    And the response body should not be empty
    And the JSON path "data" should not be null

  @conditional-empty-check
  Scenario: Check empty response for invalid resource
    Given I set base URL to "https://httpbin.org"
    When I send GET request to "/status/204"
    Then the response status code should be 204
    And the response body should be empty

  @post-with-empty-vs-nonempty
  Scenario: POST request validation
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "name": "John Doe",
        "job": "QA Engineer"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And the response body should not be empty
    And the JSON path "name" should be "John Doe"

  @authenticated-delete
  Scenario: Authenticated DELETE with empty response
    # Login first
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
    And the response body should not be empty
    And I save the response value from "token" as "authToken"

    # Delete resource with authentication
    Given I use saved value "authToken" as bearer token
    When I send DELETE request to "/api/users/2"
    Then the response status code should be 204
    And the response body should be empty

  @no-content-scenarios
  Scenario Outline: Verify empty responses for different status codes
    Given I set base URL to "https://httpbin.org"
    When I send GET request to "/status/<statusCode>"
    Then the response status code should be <statusCode>
    And the response body should be empty

    Examples:
      | statusCode |
      | 204        |
      | 205        |

  @patch-request-validation
  Scenario: PATCH request returns non-empty response
    Given I set base URL to "https://reqres.in"
    And I set request body:
      """
      {
        "name": "Updated Name",
        "job": "Senior QA"
      }
      """
    When I send PATCH request to "/api/users/2"
    Then the response status code should be 200
    And the response body should not be empty
    And the JSON path "name" should be "Updated Name"
    And the JSON path "updatedAt" should not be null