@api @delete-requests
Feature: DELETE Request API Testing
  As a QA Engineer
  I want to test DELETE endpoints
  So that I can verify resource deletion

  Background:
    Given I am an authenticated user

  @smoke @positive
  Scenario: Verify successful DELETE request
    Given I set path parameter "id" with value "1"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be 204

  @positive
  Scenario: Verify DELETE with confirmation response
    Given I set path parameter "id" with value "2"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be 200
    And the response should contain "deleted"

  @positive
  Scenario: Create and delete a resource
    # First create a resource
    Given I set request body:
      """
      {
        "name": "Temp User",
        "email": "temp@example.com"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And I save the response value from "data.id" as "tempUserId"
    
    # Now delete the created resource
    Given I use saved value "tempUserId" as path parameter "id"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be in range 200 to 204
    
    # Verify resource is deleted
    When I send GET request to "/api/users/{id}"
    Then the response status code should be 404

  @negative
  Scenario: Verify DELETE request for non-existent resource
    Given I set path parameter "id" with value "99999"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be 404

  @negative
  Scenario: Verify DELETE request without authentication
    Given I set path parameter "id" with value "1"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be in range 401 to 403

  @idempotency
  Scenario: Verify DELETE request idempotency
    Given I set path parameter "id" with value "3"
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be in range 200 to 204
    
    # Delete again - should return 404
    When I send DELETE request to "/api/users/{id}"
    Then the response status code should be 404
