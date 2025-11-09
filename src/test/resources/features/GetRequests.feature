@api @get-requests
Feature: GET Request API Testing
  As a QA Engineer
  I want to test GET endpoints
  So that I can verify the API returns correct data

  Background:
    Given I am an authenticated user

  @smoke @positive
  Scenario: Verify successful GET request
    When I send GET request to "/api/users"
    Then the response status code should be 200
    And the response time should be less than 3000 ms
    And the content type should be "application/json"
    And the JSON array "data" should not be empty

  @positive
  Scenario: Verify GET request with query parameters
    Given I set query parameter "page" with value "1"
    And I set query parameter "per_page" with value "10"
    When I send GET request to "/api/users"
    Then the response status code should be 200
    And the JSON path "page" should be "1"
    And the JSON path "per_page" should be "10"

  @positive
  Scenario: Verify GET request with path parameters
    Given I set path parameter "id" with value "123"
    When I send GET request to "/api/users/{id}"
    Then the response status code should be 200
    And the JSON path "data.id" should be "123"
    And the JSON path "data.email" should not be null

  @negative
  Scenario: Verify GET request for non-existent resource
    When I send GET request to "/api/users/99999"
    Then the response status code should be 404

  @schema-validation
  Scenario: Verify GET request response schema
    When I send GET request to "/api/users/1"
    Then the response status code should be 200
    And the response should match schema "user-schema.json"

  @data-driven
  Scenario Outline: Verify GET request for multiple users
    When I send GET request to "/api/users/<userId>"
    Then the response status code should be 200
    And the JSON path "data.id" should be "<userId>"
    And the JSON path "data.email" should not be null

    Examples:
      | userId |
      | 1      |
      | 2      |
      | 3      |

  @chained-requests
  Scenario: Verify GET request with saved value from previous response
    When I send GET request to "/api/users"
    Then the response status code should be 200
    And I save the response value from "data[0].id" as "userId"
    When I send GET request to "/api/users/{userId}"
    Then the response status code should be 200
    And the JSON path "data.id" should not be null
