pipeline {
    agent any
    tools {
        jdk 'jdk-24'
        maven 'maven-3'
    }
    parameters {
        choice(name: 'GROUPS', choices: ['unit,api,ui', 'unit', 'api', 'ui'], description: 'Which groups to run')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser for the UI tests')
    }
    triggers {
        pollSCM('H/2 * * * *')
    }
    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }
    stages {
        stage('Test') {
            steps {
                bat "mvn -B clean test -Dgroups=${params.GROUPS} -Dbrowser=${params.BROWSER} -Dheadless=true -DfailIfNoTests=true -Dmaven.test.failure.ignore=true"
            }
        }
    }
    post {
        always {
            junit 'target/surefire-reports/*.xml'
            allure results: [[path: 'target/allure-results']]
        }
        cleanup {
            deleteDir()
        }
    }
}
