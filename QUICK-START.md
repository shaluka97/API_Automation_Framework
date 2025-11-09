# Quick Start Guide

Get up and running with the API Automation Framework in 5 minutes!

## Prerequisites Check
```bash
# Check Java version (need 17+)
java -version

# Check Maven version (need 3.8+)
mvn -version
```

## Setup (2 minutes)

### 1. Navigate to project
```bash
cd api-automation-framework
```

### 2. Install dependencies
```bash
mvn clean install -DskipTests
```

## Configure Your API (3 minutes)

### Edit: `src/test/resources/config/qa.properties`

```properties
# REQUIRED: Update with your API details
base.url=https://your-api.example.com

# Choose auth type: none, basic, bearer, oauth2, apikey
auth.type=bearer

# If using bearer token:
auth.bearer.token=your_actual_token_here

# If using basic auth:
auth.username=your_username
auth.password=your_password

# If using API key:
auth.api.key=your_api_key
auth.api.key.header=X-API-Key

# If using OAuth2:
auth.oauth.client.id=your_client_id
auth.oauth.client.secret=your_client_secret
auth.oauth.token.url=https://auth.example.com/oauth/token
```

## Run Your First Test

### Option 1: Run existing example test
```bash
# Note: This will fail if you haven't configured valid endpoints
mvn clean test -Denv=qa -Dcucumber.filter.tags="@smoke"
```

### Option 2: Create your first custom test

#### Step 1: Create feature file
`src/test/resources/features/MyFirstTest.feature`

```gherkin
@api @my-test
Feature: My First API Test

  Scenario: Verify API is accessible
    When I send GET request to "/api/health"
    Then the response status code should be 200
```

#### Step 2: Run it
```bash
mvn clean test -Dcucumber.filter.tags="@my-test"
```

## View Results

Open in browser:
- **Extent Report**: `target/extent-reports/ExtentReport.html`
- **Cucumber Report**: `target/cucumber-reports/cucumber.html`

## Common Scenarios

### Test GET Endpoint
```gherkin
Scenario: Get user by ID
  Given I set path parameter "id" with value "1"
  When I send GET request to "/api/users/{id}"
  Then the response status code should be 200
  And the JSON path "data.id" should be "1"
```

### Test POST Endpoint
```gherkin
Scenario: Create new user
  Given I set request body:
    """
    {
      "name": "John Doe",
      "email": "john@example.com"
    }
    """
  When I send POST request to "/api/users"
  Then the response status code should be 201
  And the JSON path "data.name" should be "John Doe"
```

### Test with Authentication
```gherkin
Scenario: Access protected endpoint
  Given I am an authenticated user
  When I send GET request to "/api/protected"
  Then the response status code should be 200
```

### Chain Requests (Use response from first request in second)
```gherkin
Scenario: Create and fetch user
  Given I set request body from file "create-user.json"
  When I send POST request to "/api/users"
  Then the response status code should be 201
  And I save the response value from "data.id" as "userId"
  
  When I send GET request to "/api/users/{userId}"
  Then the response status code should be 200
```

## Next Steps

1. **Read the README**: Comprehensive guide with all features
2. **Check ARCHITECTURE.md**: Understand the framework design
3. **Review CI-CD-GUIDE.md**: Setup automation pipeline
4. **Explore Examples**: Check existing feature files

## Troubleshooting

### Tests fail immediately
- ✅ Check `base.url` in properties file
- ✅ Verify authentication credentials
- ✅ Ensure API is accessible

### Cannot find properties file
- ✅ Check file exists: `src/test/resources/config/qa.properties`
- ✅ Verify environment parameter: `-Denv=qa`

### Maven build fails
- ✅ Check Java version: `java -version` (need 17+)
- ✅ Check Maven version: `mvn -version` (need 3.8+)
- ✅ Clear Maven cache: `mvn clean`

### Reports not generated
- ✅ Check `target/` directory exists
- ✅ Run with: `mvn clean test` (clean first)
- ✅ Check console for errors

## Useful Commands

```bash
# Run all tests
mvn clean test

# Run smoke tests only
mvn clean test -Dcucumber.filter.tags="@smoke"

# Run on specific environment
mvn clean test -Denv=dev

# Run specific runner
mvn clean test -Dtest=SmokeTestRunner

# Generate Allure report
mvn allure:serve

# Skip tests during build
mvn clean install -DskipTests

# Run with debug logging
mvn clean test -X
```

## Get Help

- 📖 Read `README.md` for detailed documentation
- 🏗️ Check `ARCHITECTURE.md` for framework design
- 🚀 Review `CI-CD-GUIDE.md` for pipeline setup
- 💬 Open an issue for bugs/questions

---

**You're ready to go!** 🎉

Start writing your API tests using the provided step definitions, or create custom ones as needed.
