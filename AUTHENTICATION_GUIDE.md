# Authentication and Token Reuse Guide

This guide explains how to use flexible authentication and token management in your API automation framework.

## Table of Contents
- [Overview](#overview)
- [Available Step Definitions](#available-step-definitions)
- [Common Workflows](#common-workflows)
- [Examples](#examples)

---

## Overview

The framework now supports:
- **Flexible Base URLs** - Set different base URLs per test/scenario
- **Multiple Authentication Methods** - Basic Auth, Bearer Token, API Key, OAuth2
- **Token Reuse** - Login once, save token, reuse across scenarios
- **Dynamic Configuration** - Override environment configs at test level

---

## Available Step Definitions

### Base URL Configuration
```gherkin
Given I set base URL to "https://api.example.com"
```

### Authentication Methods

#### 1. Default Environment Auth
```gherkin
Given I am an authenticated user
```
Uses auth configuration from environment properties (qa.properties, dev.properties, etc.)

#### 2. Environment Auth by Type
```gherkin
Given I use "bearer" authentication
Given I use "basic" authentication
Given I use "apikey" authentication
```

#### 3. Custom Basic Authentication
```gherkin
Given I use basic authentication with username "myuser" and password "mypass"
```

#### 4. Custom Bearer Token
```gherkin
Given I use bearer token "my_custom_token_123"
```

#### 5. Custom API Key
```gherkin
Given I use API key "my_api_key" with header "X-API-Key"
```

#### 6. Custom OAuth2 Token
```gherkin
Given I use OAuth2 token "oauth2_access_token"
```

### Saving Response Values
```gherkin
And I save the response value from "token" as "authToken"
And I save the response value from "data.user.id" as "userId"
And I save the response value from "data.authentication.access_token" as "accessToken"
```

### Using Saved Values for Authentication

#### Use Saved Bearer Token
```gherkin
And I use saved value "authToken" as bearer token
```

#### Use Saved API Key
```gherkin
And I use saved value "myApiKey" as API key with header "X-API-Key"
```

#### Use Saved Value as Custom Header
```gherkin
And I use saved value "sessionId" as header "X-Session-ID"
And I use saved value "customToken" as header "Authorization"
```

#### Use Saved Value in Request Parameters
```gherkin
And I use saved value "userId" as path parameter "id"
And I use saved value "searchTerm" as query parameter "q"
```

---

## Common Workflows

### Workflow 1: Simple Login and Token Reuse

```gherkin
Scenario: Login and use token
  # Step 1: Login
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
  And I save the response value from "token" as "authToken"

  # Step 2: Use token for authenticated request
  Given I use saved value "authToken" as bearer token
  When I send GET request to "/api/users"
  Then the response status code should be 200
```

### Workflow 2: Login Once, Multiple Requests

```gherkin
Scenario: Reuse token for multiple API calls
  # Login
  Given I set base URL to "https://api.example.com"
  And I set request body:
    """
    {"email": "user@example.com", "password": "pass123"}
    """
  When I send POST request to "/login"
  Then the response status code should be 200
  And I save the response value from "access_token" as "token"

  # Request 1
  Given I use saved value "token" as bearer token
  When I send GET request to "/api/resource1"
  Then the response status code should be 200

  # Request 2
  Given I use saved value "token" as bearer token
  When I send GET request to "/api/resource2"
  Then the response status code should be 200

  # Request 3
  Given I use saved value "token" as bearer token
  And I set request body:
    """
    {"name": "New Item"}
    """
  When I send POST request to "/api/items"
  Then the response status code should be 201
```

### Workflow 3: Multi-Environment Testing

```gherkin
Scenario Outline: Test across multiple environments
  Given I set base URL to "<baseUrl>"
  And I use bearer token "<token>"
  When I send GET request to "/api/health"
  Then the response status code should be 200

  Examples:
    | baseUrl                        | token              |
    | https://dev-api.example.com    | dev_token_123      |
    | https://qa-api.example.com     | qa_token_456       |
    | https://staging-api.example.com| staging_token_789  |
```

### Workflow 4: OAuth2 Flow

```gherkin
Scenario: OAuth2 token acquisition and usage
  # Get OAuth token
  Given I set base URL to "https://auth.example.com"
  And I set request body:
    """
    {
      "client_id": "my_client",
      "client_secret": "my_secret",
      "grant_type": "client_credentials"
    }
    """
  When I send POST request to "/oauth/token"
  Then the response status code should be 200
  And I save the response value from "access_token" as "oauthToken"

  # Use OAuth token
  Given I set base URL to "https://api.example.com"
  And I use saved value "oauthToken" as bearer token
  When I send GET request to "/api/protected/data"
  Then the response status code should be 200
```

### Workflow 5: API Key from Login

```gherkin
Scenario: Get API key from login and use it
  # Login to get API key
  Given I set base URL to "https://api.example.com"
  And I use basic authentication with username "admin" and password "admin123"
  When I send POST request to "/auth/api-key"
  Then the response status code should be 200
  And I save the response value from "api_key" as "myApiKey"

  # Use API key
  Given I use saved value "myApiKey" as API key with header "X-API-Key"
  When I send GET request to "/api/data"
  Then the response status code should be 200
```

### Workflow 6: Complete CRUD with Authentication

```gherkin
Scenario: Authenticated CRUD operations
  # Login
  Given I set base URL to "https://api.example.com"
  And I set request body:
    """
    {"email": "user@test.com", "password": "test123"}
    """
  When I send POST request to "/login"
  Then the response status code should be 200
  And I save the response value from "token" as "authToken"

  # CREATE
  Given I use saved value "authToken" as bearer token
  And I set request body:
    """
    {"name": "Test Item", "description": "Test Description"}
    """
  When I send POST request to "/api/items"
  Then the response status code should be 201
  And I save the response value from "id" as "itemId"

  # READ
  Given I use saved value "authToken" as bearer token
  When I send GET request to "/api/items/{itemId}"
  Then the response status code should be 200

  # UPDATE
  Given I use saved value "authToken" as bearer token
  And I set request body:
    """
    {"name": "Updated Item", "description": "Updated Description"}
    """
  When I send PUT request to "/api/items/{itemId}"
  Then the response status code should be 200

  # DELETE
  Given I use saved value "authToken" as bearer token
  When I send DELETE request to "/api/items/{itemId}"
  Then the response status code should be 204
```

---

## Examples

### Example 1: Testing Different APIs with Different Auth

```gherkin
Scenario: Multiple APIs with different authentication
  # API 1 with Basic Auth
  Given I set base URL to "https://api1.example.com"
  And I use basic authentication with username "user1" and password "pass1"
  When I send GET request to "/data"
  Then the response status code should be 200
  And I save the response value from "id" as "api1Id"

  # API 2 with Bearer Token
  Given I set base URL to "https://api2.example.com"
  And I use bearer token "api2_token_xyz"
  And I set request body:
    """
    {"source_id": "123"}
    """
  When I send POST request to "/import"
  Then the response status code should be 201
```

### Example 2: Data-Driven Login

```gherkin
Scenario Outline: Login with different users
  Given I set base URL to "https://api.example.com"
  And I set request body:
    """
    {
      "username": "<username>",
      "password": "<password>"
    }
    """
  When I send POST request to "/login"
  Then the response status code should be 200
  And I save the response value from "token" as "userToken"

  Given I use saved value "userToken" as bearer token
  When I send GET request to "/api/profile"
  Then the response status code should be 200
  And the JSON path "username" should be "<username>"

  Examples:
    | username | password   |
    | user1    | pass1      |
    | user2    | pass2      |
    | admin    | adminpass  |
```

### Example 3: Nested Token Extraction

```gherkin
Scenario: Extract token from nested JSON
  Given I set base URL to "https://api.example.com"
  And I set request body:
    """
    {"email": "user@test.com", "password": "pass"}
    """
  When I send POST request to "/auth/login"
  Then the response status code should be 200
  # Response: {"status": "success", "data": {"auth": {"access_token": "xyz"}}}
  And I save the response value from "data.auth.access_token" as "token"

  Given I use saved value "token" as bearer token
  When I send GET request to "/api/data"
  Then the response status code should be 200
```

---

## Tips and Best Practices

1. **Login Once per Feature**: Use Background section to login and save token for all scenarios

```gherkin
Feature: User Management

  Background:
    Given I set base URL to "https://api.example.com"
    And I set request body:
      """
      {"email": "test@test.com", "password": "test123"}
      """
    When I send POST request to "/login"
    Then the response status code should be 200
    And I save the response value from "token" as "authToken"

  Scenario: Get user profile
    Given I use saved value "authToken" as bearer token
    When I send GET request to "/api/profile"
    Then the response status code should be 200
```

2. **Save Multiple Values**: Save multiple response values for complex workflows

```gherkin
And I save the response value from "token" as "authToken"
And I save the response value from "user.id" as "userId"
And I save the response value from "user.role" as "userRole"
```

3. **Environment-Specific Tokens**: Use scenario outlines for multi-environment testing

4. **Token Refresh**: Implement token refresh logic when needed

```gherkin
# Use token
Given I use saved value "oldToken" as bearer token
When I send GET request to "/api/data"
Then the response status code should be 401

# Refresh token
When I send POST request to "/auth/refresh"
Then the response status code should be 200
And I save the response value from "token" as "newToken"

# Use new token
Given I use saved value "newToken" as bearer token
When I send GET request to "/api/data"
Then the response status code should be 200
```

---

## ScenarioContext Information

The framework uses `ScenarioContext` (thread-safe) to store values during test execution:

- Values are stored per thread (safe for parallel execution)
- Values persist across steps within the same scenario
- Context is cleared after each scenario
- Can store any JSON path value from responses

---

## Support for Different Response Structures

### Simple Response
```json
{
  "token": "abc123"
}
```
```gherkin
And I save the response value from "token" as "authToken"
```

### Nested Response
```json
{
  "data": {
    "authentication": {
      "access_token": "abc123"
    }
  }
}
```
```gherkin
And I save the response value from "data.authentication.access_token" as "authToken"
```

### Array Response
```json
{
  "tokens": ["token1", "token2", "token3"]
}
```
```gherkin
And I save the response value from "tokens[0]" as "authToken"
```

---

For more examples, refer to:
- `LoginAndTokenReuse.feature`
- `RealWorldAuthExample.feature`
- `FlexibleConfigurationExample.feature`