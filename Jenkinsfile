def wsLocation = "C:\\AutomationFramework\\PlaywrightWithRestAssured"
pipeline {
    agent any
    tools {
        allure 'Allure 3'
    }
    stages {
        stage('Run Tests') {
            steps {
                ws(wsLocation) {
                    bat "${params.Command}"
                }
            }
        }
    }
    post {
        always {
            ws(wsLocation) {
                allure includeProperties: false,
                       results: [[path: 'target/allure-results']]
            }
        }
    }
}
