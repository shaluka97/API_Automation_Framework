# REST API Test Automation Framework

A comprehensive, scalable, and maintainable API test automation framework built with **Java**, **RestAssured**, and **Cucumber BDD**.

## 🚀 Framework Features

- ✅ **Modular Architecture** - Clean separation of concerns with builders, utilities, and managers
- ✅ **Multiple Authentication Support** - Basic, Bearer Token, OAuth2, API Key, and No Auth
- ✅ **BDD with Cucumber** - Human-readable test scenarios
- ✅ **Environment Management** - Easy switching between DEV, QA, and PROD
- ✅ **Request Builder Pattern** - Fluent API for building requests
- ✅ **Response Validation** - Comprehensive validation utilities
- ✅ **Schema Validation** - JSON schema validation support
- ✅ **Data-Driven Testing** - Support for parameterized tests
- ✅ **Scenario Context** - Share data between steps (thread-safe)
- ✅ **Parallel Execution** - Ready for parallel test execution
- ✅ **Multiple Reporting** - Extent Reports, Allure Reports, Cucumber HTML
- ✅ **CI/CD Ready** - Maven-based with easy Jenkins/GitLab CI integration

## 📁 Project Structure

```
api-automation-framework/
├── src/
│   ├── main/java/com/api/framework/
│   │   ├── auth/                    # Authentication handlers
│   │   │   ├── AuthenticationManager.java
│   │   │   ├── BasicAuthHandler.java
│   │   │   ├── BearerTokenAuthHandler.java
│   │   │   ├── OAuth2AuthHandler.java
│   │   │   ├── ApiKeyAuthHandler.java
│   │   │   ├── NoAuthHandler.java
│   │   │   └── AuthFactory.java
│   │   ├── builders/                # Request builders
│   │   │   └── RequestBuilder.java
│   │   ├── config/                  # Configuration management
│   │   │   └── ConfigManager.java
│   │   ├── models/                  # POJO models (add as needed)
│   │   └── utils/                   # Utility classes
│   │       ├── ResponseValidator.java
│   │       ├── TestDataManager.java
│   │       └── ScenarioContext.java
│   └── test/
│       ├── java/com/api/
│       │   ├── hooks/              # Cucumber hooks
│       │   │   └── TestHooks.java
│       │   ├── runners/            # Test runners
│       │   │   ├── TestRunner.java
│       │   │   ├── SmokeTestRunner.java
│       │   │   └── RegressionTestRunner.java
│       │   └── stepdefinitions/    # Step definitions
│       │       └── CommonStepDefinitions.java
│       └── resources/
│           ├── config/             # Environment configs
│           │   ├── dev.properties
│           │   ├── qa.properties
│           │   └── prod.properties
│           ├── features/           # Cucumber feature files
│           │   ├── GetRequests.feature
│           │   ├── PostRequests.feature
│           │   ├── UpdateRequests.feature
│           │   └── DeleteRequests.feature
│           ├── schemas/            # JSON schemas for validation
│           │   └── user-schema.json
│           ├── testdata/           # Test data files
│           │   └── create-user.json
│           ├── extent.properties
│           └── extent-config.xml
├── pom.xml
└── README.md
```

## 🛠️ Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **IDE** (IntelliJ IDEA / Eclipse / VS Code)

## ⚙️ Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd api-automation-framework
```

### 2. Install Dependencies
```bash
mvn clean install -DskipTests
```

### 3. Configure Environment
Edit the properties files in `src/test/resources/config/` with your API details:
- `dev.properties` - Development environment
- `qa.properties` - QA environment
- `prod.properties` - Production environment

## 🏃 Running Tests

### Run All Tests
```bash
mvn clean test
```

### Run Tests for Specific Environment
```bash
mvn clean test -Denv=qa
mvn clean test -Denv=dev
mvn clean test -Denv=prod
```

### Run Specific Test Suite
```bash
# Smoke Tests
mvn clean test -Dtest=SmokeTestRunner

# Regression Tests
mvn clean test -Dtest=RegressionTestRunner
```

### Run Tests with Specific Tags
```bash
# Run only smoke tests
mvn clean test -Dcucumber.filter.tags="@smoke"

# Run positive tests
mvn clean test -Dcucumber.filter.tags="@positive"

# Run GET request tests
mvn clean test -Dcucumber.filter.tags="@get-requests"

# Exclude specific tags
mvn clean test -Dcucumber.filter.tags="@api and not @skip"
```

### Run Tests in Parallel
```bash
mvn clean test -Dparallel=true -DthreadCount=3
```

## 📊 Reports

### Extent Reports
After test execution, open:
```
target/extent-reports/ExtentReport.html
```

### Cucumber HTML Report
```
target/cucumber-reports/cucumber.html
```

### Allure Report
Generate and open Allure report:
```bash
mvn allure:serve
```

Or generate static report:
```bash
mvn allure:report
```
Report will be in `target/site/allure-maven-plugin/index.html`

## 🔐 Authentication Types

The framework supports multiple authentication methods:

### 1. No Authentication
```properties
auth.type=none
```

### 2. Basic Authentication
```properties
auth.type=basic
auth.username=your_username
auth.password=your_password
```

### 3. Bearer Token
```properties
auth.type=bearer
auth.bearer.token=your_bearer_token
```

### 4. API Key
```properties
auth.type=apikey
auth.api.key=your_api_key
auth.api.key.header=X-API-Key
```

### 5. OAuth2 (Client Credentials)
```properties
auth.type=oauth2
auth.oauth.client.id=your_client_id
auth.oauth.client.secret=your_client_secret
auth.oauth.token.url=https://auth.example.com/oauth/token
```

## 📝 Writing Tests

### Sample Feature File
```gherkin
@api @smoke
Feature: User API Testing

  Background:
    Given I am an authenticated user

  Scenario: Get user by ID
    When I send GET request to "/api/users/1"
    Then the response status code should be 200
    And the JSON path "data.id" should be "1"
    And the JSON path "data.email" should not be null
```

### Using Request Builder in Code
```java
Response response = new RequestBuilder()
    .withAuth()
    .withHeader("X-Custom-Header", "value")
    .withQueryParam("page", "1")
    .withBody(userObject)
    .post("/api/users");
```

### Response Validation
```java
new ResponseValidator(response)
    .validateStatusCode(200)
    .validateResponseTime(3000)
    .validateJsonPathValue("data.name", "John Doe")
    .validateSchema("schemas/user-schema.json");
```

## 🎯 Best Practices

1. **Use Background** for common setup steps
2. **Tag scenarios** appropriately (@smoke, @regression, @positive, @negative)
3. **Keep scenarios focused** - one scenario per test case
4. **Use data-driven testing** for similar scenarios with different data
5. **Store dynamic values** in ScenarioContext for chaining requests
6. **Validate schemas** for contract testing
7. **Use descriptive names** for scenarios and steps

## 🔄 CI/CD Integration

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps {
                git 'repository-url'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn clean test -Denv=qa'
            }
        }
        stage('Report') {
            steps {
                allure includeProperties: false, 
                       jdk: '', 
                       results: [[path: 'target/allure-results']]
            }
        }
    }
}
```

### GitLab CI
```yaml
test:
  stage: test
  script:
    - mvn clean test -Denv=qa
  artifacts:
    when: always
    reports:
      junit: target/cucumber-reports/cucumber.xml
    paths:
      - target/extent-reports/
      - target/allure-results/
```

## 🚀 Future Extensions

### Schema Validation
Already supported via `ResponseValidator`:
```java
.validateSchema("schemas/user-schema.json")
```

### Data-Driven Testing
Use Cucumber Scenario Outline:
```gherkin
Scenario Outline: Test multiple users
  When I send GET request to "/api/users/<userId>"
  Then the response status code should be 200
  
  Examples:
    | userId |
    | 1      |
    | 2      |
```

### Database Validation
Add JDBC utilities in `utils` package and create step definitions.

### Performance Testing
Integrate with JMeter or Gatling for performance tests.

## 📚 Additional Resources

- [RestAssured Documentation](https://rest-assured.io/)
- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)
- [Extent Reports](https://www.extentreports.com/)
- [Allure Framework](https://docs.qameta.io/allure/)

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/NewFeature`)
3. Commit changes (`git commit -m 'Add NewFeature'`)
4. Push to branch (`git push origin feature/NewFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- Your Name - Initial work

## 📞 Support

For questions or issues, please open an issue in the repository.
