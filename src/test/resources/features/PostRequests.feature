@api @post-requests
Feature: POST Request API Testing
  As a QA Engineer
  I want to test POST endpoints
  So that I can verify resource creation

  Background:
    Given I am an authenticated user

  @smoke @positive
  Scenario: Verify successful POST request with inline body
    Given I set request body:
      """
      {
        "name": "John Doe",
        "email": "john.doe@example.com",
        "phone": "1234567890"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And the JSON path "data.name" should be "John Doe"
    And the JSON path "data.email" should be "john.doe@example.com"
    And the JSON path "id" should not be null

  @positive
  Scenario: Verify POST request with body from file
    Given I set request body from file "create-user.json"
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And the JSON path "data.name" should not be null
    And I save the response value from "data.id" as "createdUserId"

  @positive
  Scenario: Verify POST request with custom headers
    Given I set header "X-Custom-Header" with value "CustomValue"
    And I set header "X-Request-ID" with value "12345"
    And I set request body:
      """
      {
        "title": "Test Post",
        "body": "This is a test",
        "userId": 1
      }
      """
    When I send POST request to "/api/posts"
    Then the response status code should be 201
    And the response header "Content-Type" should exist

  @negative
  Scenario: Verify POST request with invalid data
    Given I set request body:
      """
      {
        "name": "",
        "email": "invalid-email"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be in range 400 to 499

  @negative
  Scenario: Verify POST request without required fields
    Given I set request body:
      """
      {
        "name": "John Doe"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 400
    And the response should contain "email"

  @schema-validation
  Scenario: Verify POST response matches schema
    Given I set request body:
      """
      {
        "name": "Jane Smith",
        "email": "jane.smith@example.com",
        "phone": "9876543210"
      }
      """
    When I send POST request to "/api/users"
    Then the response status code should be 201
    And the response should match schema "create-user-response-schema.json"
