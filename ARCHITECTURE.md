# Framework Architecture & Design Documentation

## Overview

This document provides detailed information about the architecture, design patterns, and key components of the REST API Test Automation Framework.

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Design Patterns](#design-patterns)
3. [Key Components](#key-components)
4. [Data Flow](#data-flow)
5. [Extension Points](#extension-points)

---

## Architecture Overview

The framework follows a **layered architecture** with clear separation of concerns:

```
┌─────────────────────────────────────────────────────┐
│              Test Layer (Features)                   │
│  • Cucumber Feature Files                           │
│  • Business-readable scenarios                      │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│          Step Definitions Layer                      │
│  • CommonStepDefinitions                            │
│  • Custom Step Definitions                          │
│  • Glue code between features and framework         │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│            Framework Core Layer                      │
│  • RequestBuilder (Request construction)            │
│  • ResponseValidator (Response validation)          │
│  • AuthenticationManager (Auth handling)            │
│  • ConfigManager (Configuration)                    │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│          RestAssured Library                         │
│  • HTTP Client                                       │
│  • Request/Response handling                        │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│              API Under Test                          │
└─────────────────────────────────────────────────────┘
```

---

## Design Patterns

### 1. Builder Pattern
**Used in**: RequestBuilder

**Purpose**: Provides a fluent interface for constructing complex API requests.

```java
Response response = new RequestBuilder()
    .withAuth()
    .withHeader("Content-Type", "application/json")
    .withQueryParam("page", 1)
    .withBody(requestBody)
    .post("/api/users");
```

**Benefits**:
- Readable and maintainable code
- Flexible request construction
- Method chaining

### 2. Singleton Pattern
**Used in**: ConfigManager, ScenarioContext

**Purpose**: Ensures a single instance throughout the test execution.

```java
ConfigManager config = ConfigManager.getInstance();
```

**Benefits**:
- Single source of configuration
- Thread-safe implementation
- Memory efficient

### 3. Factory Pattern
**Used in**: AuthFactory

**Purpose**: Creates appropriate authentication handlers based on configuration.

```java
AuthenticationManager authManager = AuthFactory.getAuthHandler();
```

**Benefits**:
- Loose coupling
- Easy to add new authentication types
- Centralized creation logic

### 4. Strategy Pattern
**Used in**: Authentication handlers

**Purpose**: Encapsulates different authentication algorithms.

```java
public interface AuthenticationManager {
    RequestSpecification applyAuth(RequestSpecification requestSpec);
}
```

**Benefits**:
- Interchangeable authentication strategies
- Adheres to Open/Closed Principle
- Easy to test individual strategies

### 5. Page Object Model (Adapted for APIs)
**Used in**: Step Definitions and Framework structure

**Purpose**: Separates API interaction logic from test logic.

**Benefits**:
- Reusable components
- Easy maintenance
- Clear responsibility separation

---

## Key Components

### 1. ConfigManager

**Location**: `src/main/java/com/api/framework/config/ConfigManager.java`

**Responsibilities**:
- Load environment-specific configurations
- Provide centralized access to configuration values
- Handle different environments (dev, qa, prod)

**Key Methods**:
```java
String getBaseUrl()           // Get API base URL
String getAuthType()          // Get authentication type
int getTimeout()              // Get API timeout
String getUsername()          // Get username for auth
String getPassword()          // Get password for auth
```

**Usage**:
```java
ConfigManager config = ConfigManager.getInstance();
String baseUrl = config.getBaseUrl();
```

### 2. RequestBuilder

**Location**: `src/main/java/com/api/framework/builders/RequestBuilder.java`

**Responsibilities**:
- Build REST API requests with fluent API
- Apply authentication
- Set headers, parameters, and body
- Execute HTTP methods (GET, POST, PUT, PATCH, DELETE)

**Key Methods**:
```java
withAuth()                    // Apply authentication
withHeader(key, value)        // Add header
withQueryParam(key, value)    // Add query parameter
withBody(body)                // Set request body
get(endpoint)                 // Execute GET request
post(endpoint)                // Execute POST request
```

**Usage**:
```java
RequestBuilder builder = new RequestBuilder();
Response response = builder
    .withAuth()
    .withBody(userData)
    .post("/api/users");
```

### 3. ResponseValidator

**Location**: `src/main/java/com/api/framework/utils/ResponseValidator.java`

**Responsibilities**:
- Validate response status codes
- Validate response time
- Validate JSON paths and values
- Validate response schemas
- Extract values from response

**Key Methods**:
```java
validateStatusCode(int code)           // Validate status code
validateResponseTime(long maxTime)     // Validate response time
validateJsonPathValue(path, value)     // Validate JSON value
validateSchema(schemaFile)             // Validate against schema
extractString(jsonPath)                // Extract string value
```

**Usage**:
```java
new ResponseValidator(response)
    .validateStatusCode(200)
    .validateResponseTime(3000)
    .validateJsonPathValue("data.id", "123");
```

### 4. Authentication System

**Location**: `src/main/java/com/api/framework/auth/`

**Components**:
- `AuthenticationManager` (Interface)
- `BasicAuthHandler`
- `BearerTokenAuthHandler`
- `OAuth2AuthHandler`
- `ApiKeyAuthHandler`
- `NoAuthHandler`
- `AuthFactory`

**Responsibilities**:
- Handle different authentication mechanisms
- Apply authentication to requests
- Manage OAuth2 token lifecycle

**Adding New Auth Type**:
```java
// 1. Create new handler implementing AuthenticationManager
public class CustomAuthHandler implements AuthenticationManager {
    @Override
    public RequestSpecification applyAuth(RequestSpecification spec) {
        // Implementation
        return spec;
    }
    
    @Override
    public String getAuthType() {
        return "Custom";
    }
}

// 2. Add to AuthFactory
public static AuthenticationManager getAuthHandler() {
    return switch (authType.toLowerCase()) {
        // ... existing cases
        case "custom" -> new CustomAuthHandler();
        // ...
    };
}
```

### 5. ScenarioContext

**Location**: `src/main/java/com/api/framework/utils/ScenarioContext.java`

**Responsibilities**:
- Share data between Cucumber steps
- Store API responses
- Maintain thread-safe context for parallel execution

**Key Methods**:
```java
setContext(key, value)        // Store value
getContext(key)               // Retrieve value
setResponse(response)         // Store API response
getResponse()                 // Get API response
clearContext()                // Clear all data
```

**Usage**:
```java
// In one step
ScenarioContext.setContext("userId", "123");

// In another step
String userId = ScenarioContext.getContext("userId", String.class);
```

### 6. TestDataManager

**Location**: `src/main/java/com/api/framework/utils/TestDataManager.java`

**Responsibilities**:
- Read test data from files
- Convert JSON to objects and vice versa
- Template processing with placeholders

**Key Methods**:
```java
readJsonFile(fileName, Class)          // Read JSON to object
readJsonFileAsString(fileName)         // Read JSON as string
writeJsonFile(fileName, data)          // Write object to JSON
replacePlaceholders(template, map)     // Replace placeholders
```

**Usage**:
```java
User user = TestDataManager.readJsonFile("user.json", User.class);
String json = TestDataManager.toJsonString(user);
```

### 7. Test Hooks

**Location**: `src/test/java/com/api/hooks/TestHooks.java`

**Responsibilities**:
- Setup before each scenario
- Cleanup after each scenario
- Attach artifacts to reports
- Handle failed scenarios

**Key Hooks**:
```java
@Before                       // Runs before each scenario
@After                        // Runs after each scenario
@After(failed)               // Runs after failed scenarios
```

---

## Data Flow

### Typical Test Execution Flow

```
1. Cucumber reads feature file
   │
   ├─→ Calls @Before hooks
   │    └─→ TestHooks.beforeScenario()
   │         ├─→ Initialize ScenarioContext
   │         ├─→ Load ConfigManager
   │         └─→ Configure RestAssured
   │
2. Execute scenario steps
   │
   ├─→ Step Definition called
   │    │
   │    ├─→ Create RequestBuilder
   │    │    └─→ Load configuration
   │    │         └─→ Set base URL from ConfigManager
   │    │
   │    ├─→ Apply Authentication
   │    │    └─→ AuthFactory.getAuthHandler()
   │    │         └─→ Returns appropriate auth handler
   │    │              └─→ Apply auth to request
   │    │
   │    ├─→ Build and execute request
   │    │    ├─→ Add headers/params/body
   │    │    └─→ Execute HTTP method
   │    │         └─→ Get Response
   │    │
   │    ├─→ Store response in ScenarioContext
   │    │
   │    └─→ Validate response
   │         └─→ ResponseValidator.validate*()
   │              ├─→ Check status code
   │              ├─→ Check response time
   │              ├─→ Check JSON paths
   │              └─→ Check schema
   │
3. Calls @After hooks
   │
   └─→ TestHooks.afterScenario()
        ├─→ Attach response to report
        ├─→ Clear ScenarioContext
        └─→ Log scenario status
```

---

## Extension Points

### 1. Adding New Step Definitions

Create a new class in `src/test/java/com/api/stepdefinitions/`:

```java
public class CustomStepDefinitions {
    
    @Given("custom step")
    public void customStep() {
        // Implementation
    }
}
```

### 2. Adding New Authentication Type

1. Create handler implementing `AuthenticationManager`
2. Add case in `AuthFactory`
3. Add config properties in `.properties` files

### 3. Adding Custom Validators

Extend `ResponseValidator` or create utility:

```java
public class CustomValidator {
    
    public static void validateCustomLogic(Response response) {
        // Custom validation logic
    }
}
```

### 4. Adding Database Validation

Create a database utility:

```java
public class DatabaseUtil {
    
    public static ResultSet executeQuery(String query) {
        // JDBC implementation
        return resultSet;
    }
}
```

### 5. Adding Performance Metrics

```java
public class PerformanceMonitor {
    
    public static void recordMetrics(Response response) {
        long responseTime = response.getTime();
        // Store/analyze metrics
    }
}
```

### 6. Adding Custom Reports

Implement Cucumber plugin:

```java
public class CustomReporter implements EventListener {
    
    @Override
    public void setEventPublisher(EventPublisher publisher) {
        // Subscribe to events
    }
}
```

---

## Thread Safety

The framework is designed for parallel execution:

1. **ConfigManager**: Singleton with thread-safe initialization
2. **ScenarioContext**: ThreadLocal implementation
3. **RequestBuilder**: Stateless, new instance per use
4. **ResponseValidator**: Immutable response reference

To enable parallel execution:
```xml
<configuration>
    <parallel>methods</parallel>
    <threadCount>3</threadCount>
</configuration>
```

---

## Error Handling

### Exception Hierarchy
```
RuntimeException
│
├── ConfigurationException (Config loading issues)
├── AuthenticationException (Auth failures)
├── ValidationException (Validation failures)
└── TestDataException (Test data issues)
```

### Best Practices
1. Fail fast on configuration errors
2. Provide meaningful error messages
3. Log errors with context
4. Attach relevant artifacts on failure

---

## Performance Considerations

1. **Connection Pooling**: RestAssured handles internally
2. **Request Timeout**: Configurable per environment
3. **Retry Logic**: Can be added using interceptors
4. **Resource Cleanup**: Handled in @After hooks
5. **Parallel Execution**: Supported with thread-local context

---

## Security

1. **Sensitive Data**: Never commit to version control
2. **Environment Variables**: Use for secrets
3. **Encrypted Properties**: Consider for prod configs
4. **Token Management**: Auto-refresh for OAuth2
5. **SSL/TLS**: Validation can be relaxed for test envs

---

## Testing the Framework

### Unit Tests
```java
@Test
public void testConfigManager() {
    ConfigManager config = ConfigManager.getInstance();
    assertNotNull(config.getBaseUrl());
}
```

### Integration Tests
```java
@Test
public void testRequestBuilder() {
    Response response = new RequestBuilder()
        .get("/api/health");
    assertEquals(200, response.getStatusCode());
}
```

---

## Maintenance Guidelines

1. **Keep dependencies updated**: Regular security patches
2. **Review logs**: Identify flaky tests
3. **Refactor duplicates**: DRY principle
4. **Document changes**: Update this file
5. **Version control**: Tag stable releases
6. **Code reviews**: Mandatory for changes
7. **Test coverage**: Aim for >80%

---

## Future Enhancements

1. **Contract Testing**: Integrate Pact
2. **Mock Server**: WireMock integration
3. **GraphQL Support**: Add GraphQL utilities
4. **WebSocket Testing**: Real-time API testing
5. **Advanced Reporting**: Custom dashboards
6. **AI-Powered Validation**: ML-based assertions
7. **Multi-Environment Parallel**: Test across envs simultaneously

---

## Support & Contribution

For questions, issues, or contributions:
- Open an issue in the repository
- Submit a pull request
- Contact the team lead

---

**Document Version**: 1.0  
**Last Updated**: 2024  
**Maintained By**: QA Team
