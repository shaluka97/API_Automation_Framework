# CI/CD Integration Guide

This guide provides detailed instructions for integrating the API automation framework with various CI/CD tools.

## Table of Contents
1. [Jenkins Integration](#jenkins-integration)
2. [GitLab CI Integration](#gitlab-ci-integration)
3. [GitHub Actions Integration](#github-actions-integration)
4. [Azure DevOps Integration](#azure-devops-integration)
5. [Docker Integration](#docker-integration)
6. [Scheduling Tests](#scheduling-tests)

---

## Jenkins Integration

### Prerequisites
- Jenkins server installed and running
- Maven plugin installed
- JDK 17 configured
- Allure plugin installed (optional)

### Setup Steps

#### 1. Create a New Pipeline Job
- Go to Jenkins Dashboard → New Item
- Enter job name and select "Pipeline"
- Click OK

#### 2. Configure Pipeline
- In "Pipeline" section, select "Pipeline script from SCM"
- Choose your SCM (Git)
- Add repository URL
- Specify branch
- Script Path: `Jenkinsfile`

#### 3. Configure Parameters (Optional)
Add the following parameters:
- **ENVIRONMENT**: Choice Parameter (qa, dev, prod)
- **TEST_SUITE**: Choice Parameter (all, smoke, regression)
- **TAG**: String Parameter (default: @api)

#### 4. Build Triggers
Configure based on needs:
- Poll SCM: `H/15 * * * *` (every 15 minutes)
- Build periodically: `H 2 * * *` (daily at 2 AM)
- GitHub webhook trigger

### Running Tests
```bash
# Using Jenkins CLI
java -jar jenkins-cli.jar -s http://jenkins-server/ build "API-Tests" \
  -p ENVIRONMENT=qa \
  -p TEST_SUITE=smoke

# Using REST API
curl -X POST http://jenkins-server/job/API-Tests/buildWithParameters \
  --user username:token \
  --data ENVIRONMENT=qa \
  --data TEST_SUITE=smoke
```

### Viewing Reports
Reports are published as build artifacts:
- Cucumber HTML Report: `Build → Cucumber HTML Report`
- Extent Report: `Build → Extent Report`
- Allure Report: `Build → Allure Report`

---

## GitLab CI Integration

### Setup Steps

#### 1. Add .gitlab-ci.yml
The `.gitlab-ci.yml` file is already provided in the project root.

#### 2. Configure CI/CD Variables
Go to Settings → CI/CD → Variables and add:
- `QA_BASE_URL`: QA environment URL
- `QA_API_KEY`: QA API key (masked)
- `PROD_BASE_URL`: Production URL
- `PROD_API_KEY`: Production API key (masked)

#### 3. Configure Runners
Ensure you have runners available:
- Go to Settings → CI/CD → Runners
- Use shared runners or set up specific runners

### Pipeline Stages
1. **Build**: Compile the project
2. **Test**: Run tests on different environments
3. **Report**: Generate Allure reports

### Viewing Reports
- Go to CI/CD → Jobs → Select job
- Browse artifacts to view reports
- Download artifacts for local viewing

### Scheduled Pipelines
1. Go to CI/CD → Schedules
2. Click "New schedule"
3. Set interval (e.g., daily at 2 AM)
4. Target branch: main
5. Save

---

## GitHub Actions Integration

### Setup

Create `.github/workflows/api-tests.yml`:

```yaml
name: API Test Automation

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM UTC
  workflow_dispatch:
    inputs:
      environment:
        description: 'Environment'
        required: true
        default: 'qa'
        type: choice
        options:
          - dev
          - qa
          - prod
      test_suite:
        description: 'Test Suite'
        required: true
        default: 'all'
        type: choice
        options:
          - all
          - smoke
          - regression

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: maven
    
    - name: Run tests
      run: |
        if [ "${{ github.event.inputs.test_suite }}" == "smoke" ]; then
          mvn clean test -Dtest=SmokeTestRunner -Denv=${{ github.event.inputs.environment }}
        elif [ "${{ github.event.inputs.test_suite }}" == "regression" ]; then
          mvn clean test -Dtest=RegressionTestRunner -Denv=${{ github.event.inputs.environment }}
        else
          mvn clean test -Denv=${{ github.event.inputs.environment }}
        fi
    
    - name: Generate Allure Report
      if: always()
      run: mvn allure:report
    
    - name: Upload Test Reports
      if: always()
      uses: actions/upload-artifact@v3
      with:
        name: test-reports
        path: |
          target/cucumber-reports/
          target/extent-reports/
          target/site/allure-maven-plugin/
        retention-days: 7
    
    - name: Publish Test Results
      if: always()
      uses: dorny/test-reporter@v1
      with:
        name: API Test Results
        path: target/cucumber-reports/cucumber.xml
        reporter: java-junit
```

---

## Azure DevOps Integration

### Setup

Create `azure-pipelines.yml`:

```yaml
trigger:
  branches:
    include:
      - main
      - develop

pool:
  vmImage: 'ubuntu-latest'

variables:
  MAVEN_CACHE_FOLDER: $(Pipeline.Workspace)/.m2/repository
  MAVEN_OPTS: '-Dmaven.repo.local=$(MAVEN_CACHE_FOLDER)'

parameters:
  - name: environment
    displayName: Environment
    type: string
    default: qa
    values:
      - dev
      - qa
      - prod
  - name: testSuite
    displayName: Test Suite
    type: string
    default: all
    values:
      - all
      - smoke
      - regression

stages:
- stage: Build
  jobs:
  - job: BuildJob
    steps:
    - task: Maven@3
      displayName: 'Maven Build'
      inputs:
        mavenPomFile: 'pom.xml'
        goals: 'clean compile'
        options: '-B'
        javaHomeOption: 'JDKVersion'
        jdkVersionOption: '1.17'

- stage: Test
  dependsOn: Build
  jobs:
  - job: TestJob
    steps:
    - task: Maven@3
      displayName: 'Run API Tests'
      inputs:
        mavenPomFile: 'pom.xml'
        goals: 'test'
        options: '-Denv=${{ parameters.environment }}'
        testRunTitle: 'API Tests - ${{ parameters.environment }}'
        javaHomeOption: 'JDKVersion'
        jdkVersionOption: '1.17'
    
    - task: PublishTestResults@2
      displayName: 'Publish Test Results'
      condition: always()
      inputs:
        testResultsFormat: 'JUnit'
        testResultsFiles: '**/cucumber.xml'
        searchFolder: '$(System.DefaultWorkingDirectory)/target/cucumber-reports'
    
    - task: PublishBuildArtifacts@1
      displayName: 'Publish Reports'
      condition: always()
      inputs:
        PathtoPublish: '$(System.DefaultWorkingDirectory)/target'
        ArtifactName: 'test-reports'
```

---

## Docker Integration

### Dockerfile

Create `Dockerfile`:

```dockerfile
FROM maven:3.8-openjdk-17

WORKDIR /app

# Copy project files
COPY pom.xml .
COPY src ./src

# Download dependencies
RUN mvn dependency:go-offline

# Set environment variable
ENV ENV=qa

# Run tests
CMD ["mvn", "clean", "test", "-Denv=${ENV}"]
```

### Docker Compose

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  api-tests:
    build: .
    environment:
      - ENV=${TEST_ENV:-qa}
      - TEST_SUITE=${TEST_SUITE:-all}
    volumes:
      - ./target:/app/target
    command: >
      sh -c "
        if [ '$TEST_SUITE' = 'smoke' ]; then
          mvn clean test -Dtest=SmokeTestRunner -Denv=$ENV
        elif [ '$TEST_SUITE' = 'regression' ]; then
          mvn clean test -Dtest=RegressionTestRunner -Denv=$ENV
        else
          mvn clean test -Denv=$ENV
        fi
      "
```

### Running with Docker

```bash
# Build image
docker build -t api-tests .

# Run tests
docker run -e ENV=qa api-tests

# Using Docker Compose
docker-compose up

# With environment variables
TEST_ENV=prod TEST_SUITE=smoke docker-compose up
```

---

## Scheduling Tests

### Jenkins Scheduled Builds

Use cron syntax in Jenkins:
```
# Daily at 2 AM
H 2 * * *

# Every 4 hours
H */4 * * *

# Monday to Friday at 9 AM
H 9 * * 1-5

# Multiple times
H 2,14 * * *  # 2 AM and 2 PM
```

### GitLab Schedules

1. Go to CI/CD → Schedules
2. Click "New schedule"
3. Interval: Custom
4. Cron syntax: `0 2 * * *`
5. Target branch: main
6. Variables:
   - `ENVIRONMENT`: qa
   - `TEST_SUITE`: regression

### GitHub Actions Cron

In workflow file:
```yaml
on:
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM UTC
```

---

## Best Practices

1. **Use Environment Variables**: Store sensitive data as secrets/variables
2. **Cache Dependencies**: Cache Maven dependencies to speed up builds
3. **Parallel Execution**: Run tests in parallel when possible
4. **Fail Fast**: Configure to fail fast on critical errors
5. **Notifications**: Set up email/Slack notifications for build status
6. **Retention Policy**: Set appropriate artifact retention periods
7. **Resource Management**: Clean up old reports and artifacts
8. **Branch Strategy**: Run different test suites on different branches
9. **Manual Approval**: Use manual approval for production tests
10. **Monitoring**: Monitor pipeline execution times and failure rates

---

## Troubleshooting

### Common Issues

1. **Maven not found**
   - Ensure Maven is installed/configured
   - Check PATH variable

2. **Tests fail in CI but pass locally**
   - Check environment configurations
   - Verify network access
   - Review CI logs for errors

3. **Reports not generated**
   - Ensure report plugins are configured
   - Check artifact paths
   - Verify disk space

4. **Timeout issues**
   - Increase timeout values
   - Optimize test execution
   - Check network latency

---

## Support

For issues or questions:
- Check the main README.md
- Review Jenkins/GitLab/GitHub documentation
- Open an issue in the repository
