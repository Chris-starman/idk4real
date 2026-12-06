pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('ProcessServletTest') {
            steps {
                bat 'mvn -B -Dtest=ProcessServletTest test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package WAR') {
            steps {
                bat 'mvn -B -DskipTests package'
            }
        }

        stage('Filesystem and dependency scan') {
            steps {
                bat 'docker run --rm -v "%WORKSPACE%:/work" -w /work aquasec/trivy:0.70.0 fs --scanners vuln,secret,misconfig --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1 --skip-dirs /work/target /work'
            }
        }

        stage('Build image') {
            steps {
                bat 'docker build -t idk4real-server:ci .'
            }
        }

        stage('Image scan') {
            steps {
                bat 'docker save -o "%WORKSPACE%\\idk4real-server-ci.tar" idk4real-server:ci'
                bat 'docker run --rm -v "%WORKSPACE%:/work" -w /work aquasec/trivy:0.70.0 image --input /work/idk4real-server-ci.tar --scanners vuln,secret,misconfig --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1'
            }
            post {
                always {
                    bat 'if exist "%WORKSPACE%\\idk4real-server-ci.tar" del /q "%WORKSPACE%\\idk4real-server-ci.tar"'
                }
            }
        }
    }
}
