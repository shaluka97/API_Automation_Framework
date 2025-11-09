pipeline {
    agent any
    
    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['qa', 'dev', 'prod'],
            description: 'Select the environment to run tests against'
        )
        choice(
            name: 'TEST_SUITE',
            choices: ['all', 'smoke', 'regression'],
            description: 'Select the test suite to execute'
        )
        string(
            name: 'TAG',
            defaultValue: '@api',
            description: 'Cucumber tags to execute (e.g., @smoke, @regression)'
        )
    }
    
    tools {
        maven 'Maven-3.8'
        jdk 'JDK-17'
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code from repository...'
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                echo 'Building the project...'
                sh 'mvn clean compile'
            }
        }
        
        stage('Run Tests') {
            steps {
                script {
                    echo "Running ${params.TEST_SUITE} tests on ${params.ENVIRONMENT} environment"
                    
                    def testCommand = "mvn clean test -Denv=${params.ENVIRONMENT}"
                    
                    if (params.TEST_SUITE == 'smoke') {
                        testCommand += " -Dtest=SmokeTestRunner"
                    } else if (params.TEST_SUITE == 'regression') {
                        testCommand += " -Dtest=RegressionTestRunner"
                    }
                    
                    if (params.TAG != '@api') {
                        testCommand += " -Dcucumber.filter.tags='${params.TAG}'"
                    }
                    
                    sh testCommand
                }
            }
        }
        
        stage('Generate Allure Report') {
            steps {
                echo 'Generating Allure Report...'
                allure includeProperties: false,
                       jdk: '',
                       results: [[path: 'target/allure-results']]
            }
        }
        
        stage('Publish Reports') {
            steps {
                echo 'Publishing test reports...'
                
                // Publish Cucumber HTML Report
                publishHTML(target: [
                    allowMissing: false,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'target/cucumber-reports',
                    reportFiles: 'cucumber.html',
                    reportName: 'Cucumber HTML Report'
                ])
                
                // Publish Extent Report
                publishHTML(target: [
                    allowMissing: false,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'target/extent-reports',
                    reportFiles: 'ExtentReport.html',
                    reportName: 'Extent Report'
                ])
                
                // Publish JUnit results
                junit testResults: 'target/cucumber-reports/cucumber.xml',
                      allowEmptyResults: true
            }
        }
    }
    
    post {
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
        
        success {
            echo 'Pipeline executed successfully!'
            emailext(
                subject: "SUCCESS: API Tests - ${params.ENVIRONMENT} Environment",
                body: """
                    <h2>Test Execution Successful</h2>
                    <p><b>Environment:</b> ${params.ENVIRONMENT}</p>
                    <p><b>Test Suite:</b> ${params.TEST_SUITE}</p>
                    <p><b>Build URL:</b> ${env.BUILD_URL}</p>
                    <p>Check the attached reports for details.</p>
                """,
                to: 'team@example.com',
                mimeType: 'text/html'
            )
        }
        
        failure {
            echo 'Pipeline failed!'
            emailext(
                subject: "FAILURE: API Tests - ${params.ENVIRONMENT} Environment",
                body: """
                    <h2>Test Execution Failed</h2>
                    <p><b>Environment:</b> ${params.ENVIRONMENT}</p>
                    <p><b>Test Suite:</b> ${params.TEST_SUITE}</p>
                    <p><b>Build URL:</b> ${env.BUILD_URL}</p>
                    <p>Please check the console output and reports.</p>
                """,
                to: 'team@example.com',
                mimeType: 'text/html'
            )
        }
        
        unstable {
            echo 'Some tests failed!'
        }
    }
}
