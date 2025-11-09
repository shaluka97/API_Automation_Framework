@api @update-requests
Feature: PUT and PATCH Request API Testing
  As a QA Engineer
  I want to test PUT and PATCH endpoints
  So that I can verify resource updates

  Background:
    Given I am an authenticated user

  @smoke @positive
  Scenario: Verify successful PUT request (full update)
    Given I set path parameter "id" with value "1"
    And I set request body:
      """
      {
        "name": "Updated Name",
        "email": "updated.email@example.com",
        "phone": "1111111111",
        "address": "123 Updated St"
      }
      """
    When I send PUT request to "/api/users/{id}"
    Then the response status code should be 200
    And the JSON path "data.name" should be "Updated Name"
    And the JSON path "data.email" should be "updated.email@example.com"

  @positive
  Scenario: Verify successful PATCH request (partial update)
    Given I set path parameter "id" with value "2"
    And I set request body:
      """
      {
        "phone": "2222222222"
      }
      """
    When I send PATCH request to "/api/users/{id}"
    Then the response status code should be 200
    And the JSON path "data.phone" should be "2222222222"

  @positive
  Scenario: Verify update using saved ID
    # First create a resource
    Given I set request body:
      """
      {
        "name": "Test User",
        "email": "test@example.com"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And I save the response value from "data.id" as "userId"
    
    # Now update the created resource
    Given I use saved value "userId" as path parameter "id"
    And I set request body:
      """
      {
        "name": "Updated Test User",
        "email": "updated.test@example.com"
      }
      """
    When I send PUT request to "/api/users/{id}"
    Then the response status code should be 200
    And the JSON path "data.name" should be "Updated Test User"

  @negative
  Scenario: Verify PUT request for non-existent resource
    Given I set path parameter "id" with value "99999"
    And I set request body:
      """
      {
        "name": "Non Existent",
        "email": "nonexistent@example.com"
      }
      """
    When I send PUT request to "/api/users/{id}"
    Then the response status code should be 404

  @negative
  Scenario: Verify PATCH request with invalid data
    Given I set path parameter "id" with value "1"
    And I set request body:
      """
      {
        "email": "invalid-email-format"
      }
      """
    When I send PATCH request to "/api/users/{id}"
    Then the response status code should be in range 400 to 499
