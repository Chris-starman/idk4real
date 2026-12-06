pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                git credentialsId: 'github-token-auth',
                    url: 'https://github.com/Chris-starman/idk4real.git',
                    branch: 'master'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn -B clean verify -DskipITs'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/*-reports/*.xml'
                }
            }
        }

        stage('Filesystem and dependency scan') {
            steps {
                bat 'trivy fs --scanners vuln,secret,misconfig --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1 .'
            }
        }

        stage('Build image') {
            steps {
                bat 'docker build -t idk4real-server:ci .'
            }
        }

        stage('Image scan') {
            steps {
                bat 'trivy image --scanners vuln,secret,misconfig --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1 idk4real-server:ci'
            }
        }
    }
}
