
pipeline {
    agent {
        docker {
            image 'my-maven-git'
            args '--network ci-network'
        }
    }

    options {
        skipDefaultCheckout(true)
    }

    environment {
        SONAR_HOST_URL = 'http://sonarqube:9000'
    }

    stages {
        stage('Clone') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean verify'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                        -Dsonar.projectKey=TPPipeLine-BibilouAdam \
                        -Dsonar.host.url=$SONAR_HOST_URL
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline termine avec succes'
        }
        failure {
            echo 'Echec du pipeline'
        }
    }
}
