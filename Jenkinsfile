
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
                dir('maven') {
                    sh 'mvn clean verify -Ddependency-check.skip=true'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('maven') {
                    withCredentials([
                        string(
                            credentialsId: 'sonar-token',
                            variable: 'SONAR_TOKEN'
                        )
                    ]) {
                        sh '''
                            mvn sonar:sonar \
                            -Dsonar.projectKey=TPPipeLine-BibilouAdam \
                            -Dsonar.host.url=$SONAR_HOST_URL
                        '''
                    }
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
